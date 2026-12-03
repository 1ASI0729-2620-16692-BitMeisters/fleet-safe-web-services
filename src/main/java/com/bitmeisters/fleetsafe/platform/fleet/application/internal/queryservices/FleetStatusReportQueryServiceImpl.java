package com.bitmeisters.fleetsafe.platform.fleet.application.internal.queryservices;

import com.bitmeisters.fleetsafe.platform.fleet.application.internal.outboundservices.acl.ExternalDocumentationService;
import com.bitmeisters.fleetsafe.platform.fleet.application.internal.outboundservices.acl.ExternalEvaluationService;
import com.bitmeisters.fleetsafe.platform.fleet.application.internal.outboundservices.acl.ExternalIncidentsService;
import com.bitmeisters.fleetsafe.platform.fleet.application.queryservices.FleetStatusReport;
import com.bitmeisters.fleetsafe.platform.fleet.application.queryservices.FleetStatusReportQueryService;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.aggregates.Vehicle;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.queries.GetFleetStatusReportQuery;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleStatus;
import com.bitmeisters.fleetsafe.platform.fleet.domain.repositories.FleetRepository;
import com.bitmeisters.fleetsafe.platform.fleet.domain.repositories.VehicleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class FleetStatusReportQueryServiceImpl implements FleetStatusReportQueryService {

    private final FleetRepository fleetRepository;
    private final VehicleRepository vehicleRepository;
    private final ExternalEvaluationService externalEvaluationService;
    private final ExternalIncidentsService externalIncidentsService;
    private final ExternalDocumentationService externalDocumentationService;

    public FleetStatusReportQueryServiceImpl(FleetRepository fleetRepository,
                                             VehicleRepository vehicleRepository,
                                             ExternalEvaluationService externalEvaluationService,
                                             ExternalIncidentsService externalIncidentsService,
                                             ExternalDocumentationService externalDocumentationService) {
        this.fleetRepository = fleetRepository;
        this.vehicleRepository = vehicleRepository;
        this.externalEvaluationService = externalEvaluationService;
        this.externalIncidentsService = externalIncidentsService;
        this.externalDocumentationService = externalDocumentationService;
    }

    @Override
    public Optional<FleetStatusReport> handle(GetFleetStatusReportQuery query) {
        var fleetId = query.fleetId();
        if (fleetId != null && !fleetRepository.existsByIdAndCompanyId(fleetId, query.companyId())) {
            return Optional.empty();
        }
        var vehicles = vehicleRepository.findAllByCompanyId(query.companyId()).stream()
                .filter(vehicle -> fleetId == null || vehicle.getFleetId().equals(fleetId))
                .toList();
        log.debug("Reporting {} vehicles of company {}", vehicles.size(), query.companyId().value());
        return Optional.of(new FleetStatusReport(
                fleetId == null ? null : fleetId.value(),
                vehicles.size(),
                countByStatus(vehicles),
                notEnabledVehicles(vehicles),
                openIncidents(vehicles),
                documentAlerts(vehicles)));
    }

    private FleetStatusReport.VehiclesByStatus countByStatus(List<Vehicle> vehicles) {
        return new FleetStatusReport.VehiclesByStatus(
                count(vehicles, VehicleStatus.ENABLED),
                count(vehicles, VehicleStatus.OBSERVED),
                count(vehicles, VehicleStatus.NOT_ENABLED));
    }

    private long count(List<Vehicle> vehicles, VehicleStatus status) {
        return vehicles.stream().filter(vehicle -> vehicle.getCurrentStatus() == status).count();
    }

    private List<FleetStatusReport.NotEnabledVehicle> notEnabledVehicles(List<Vehicle> vehicles) {
        return vehicles.stream()
                .filter(vehicle -> vehicle.getCurrentStatus() == VehicleStatus.NOT_ENABLED)
                .map(vehicle -> new FleetStatusReport.NotEnabledVehicle(vehicle.getId(), vehicle.getPlate().value(),
                        externalEvaluationService.blockingCausesOf(vehicle.getId())))
                .toList();
    }

    private List<FleetStatusReport.VehicleOpenIncidents> openIncidents(List<Vehicle> vehicles) {
        return vehicles.stream()
                .map(vehicle -> new FleetStatusReport.VehicleOpenIncidents(vehicle.getId(), vehicle.getPlate().value(),
                        externalIncidentsService.openIncidentsOf(vehicle.getId())))
                .filter(entry -> !entry.incidents().isEmpty())
                .toList();
    }

    private List<FleetStatusReport.VehicleDocumentAlerts> documentAlerts(List<Vehicle> vehicles) {
        return vehicles.stream()
                .map(vehicle -> new FleetStatusReport.VehicleDocumentAlerts(vehicle.getId(), vehicle.getPlate().value(),
                        externalDocumentationService.documentAlertsOf(vehicle.getId())))
                .filter(entry -> !entry.documents().isEmpty())
                .toList();
    }
}