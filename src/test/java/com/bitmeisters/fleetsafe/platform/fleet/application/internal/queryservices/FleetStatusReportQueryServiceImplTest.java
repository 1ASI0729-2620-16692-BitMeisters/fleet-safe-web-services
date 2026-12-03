package com.bitmeisters.fleetsafe.platform.fleet.application.internal.queryservices;

import com.bitmeisters.fleetsafe.platform.fleet.application.internal.outboundservices.acl.ExternalDocumentationService;
import com.bitmeisters.fleetsafe.platform.fleet.application.internal.outboundservices.acl.ExternalEvaluationService;
import com.bitmeisters.fleetsafe.platform.fleet.application.internal.outboundservices.acl.ExternalIncidentsService;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.aggregates.Vehicle;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.queries.GetFleetStatusReportQuery;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.FleetId;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.LoadCapacity;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.ManufacturingYear;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.Plate;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleBrand;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleModel;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleStatus;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleType;
import com.bitmeisters.fleetsafe.platform.fleet.domain.repositories.FleetRepository;
import com.bitmeisters.fleetsafe.platform.fleet.domain.repositories.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FleetStatusReportQueryServiceImplTest {

    @Mock
    private FleetRepository fleetRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ExternalEvaluationService externalEvaluationService;

    @Mock
    private ExternalIncidentsService externalIncidentsService;

    @Mock
    private ExternalDocumentationService externalDocumentationService;

    @InjectMocks
    private FleetStatusReportQueryServiceImpl service;

    private final CompanyId companyId = new CompanyId(UUID.randomUUID());
    private final FleetId fleetId = new FleetId(UUID.randomUUID());

    private Vehicle vehicle(FleetId fleet, String plate, VehicleStatus status) {
        return Vehicle.restore(UUID.randomUUID(), fleet, new Plate(plate), new VehicleBrand("Volvo"),
                new VehicleModel("FH 540"), new ManufacturingYear(2024), VehicleType.LARGE,
                new LoadCapacity(new BigDecimal("30000")), status, Instant.now(), Instant.now());
    }

    @Test
    void countsTheVehiclesOfTheFleetAndExplainsTheOnesNotEnabled() {
        var enabled = vehicle(fleetId, "AAA-111", VehicleStatus.ENABLED);
        var blocked = vehicle(fleetId, "BBB-222", VehicleStatus.NOT_ENABLED);
        var otherFleet = vehicle(new FleetId(UUID.randomUUID()), "CCC-333", VehicleStatus.OBSERVED);
        when(fleetRepository.existsByIdAndCompanyId(fleetId, companyId)).thenReturn(true);
        when(vehicleRepository.findAllByCompanyId(companyId)).thenReturn(List.of(enabled, blocked, otherFleet));
        when(externalEvaluationService.blockingCausesOf(blocked.getId())).thenReturn(List.of("Failed brakes"));

        var report = service.handle(new GetFleetStatusReportQuery(companyId, fleetId)).orElseThrow();

        assertThat(report.totalVehicles()).isEqualTo(2);
        assertThat(report.vehiclesByStatus().enabled()).isEqualTo(1);
        assertThat(report.vehiclesByStatus().observed()).isZero();
        assertThat(report.vehiclesByStatus().notEnabled()).isEqualTo(1);
        assertThat(report.notEnabledVehicles()).singleElement()
                .satisfies(entry -> assertThat(entry.causes()).containsExactly("Failed brakes"));
        assertThat(report.openIncidents()).isEmpty();
        assertThat(report.documentAlerts()).isEmpty();
    }

    @Test
    void isEmptyWhenTheFleetIsNotOfTheCompany() {
        when(fleetRepository.existsByIdAndCompanyId(fleetId, companyId)).thenReturn(false);

        assertThat(service.handle(new GetFleetStatusReportQuery(companyId, fleetId))).isEmpty();

        verify(vehicleRepository, never()).findAllByCompanyId(companyId);
    }
}