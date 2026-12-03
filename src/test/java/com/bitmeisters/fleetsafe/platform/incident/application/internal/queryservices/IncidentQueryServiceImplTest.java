package com.bitmeisters.fleetsafe.platform.incident.application.internal.queryservices;

import com.bitmeisters.fleetsafe.platform.incident.domain.model.aggregates.Incident;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.queries.GetIncidentsByVehicleIdQuery;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentOrigin;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentSeverity;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentStatus;
import com.bitmeisters.fleetsafe.platform.incident.domain.repositories.IncidentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IncidentQueryServiceImplTest {

    @Mock
    private IncidentRepository incidentRepository;

    @InjectMocks
    private IncidentQueryServiceImpl incidentQueryService;

    private final UUID vehicleId = UUID.randomUUID();

    private Incident incident(IncidentStatus status, Instant reportedAt) {
        return Incident.restore(UUID.randomUUID(), vehicleId, UUID.randomUUID(), null, IncidentOrigin.OPERATION,
                "The brakes make noise.", IncidentSeverity.HIGH, status, UUID.randomUUID(), reportedAt,
                null, null, reportedAt, reportedAt);
    }

    @Test
    void givesTheHistoryOfAVehicleFromTheLatestReport() {
        var newer = incident(IncidentStatus.IN_REVIEW, Instant.parse("2026-12-01T10:00:00Z"));
        var older = incident(IncidentStatus.RESOLVED, Instant.parse("2026-11-20T10:00:00Z"));
        when(incidentRepository.findAllByVehicleIdOrderByReportedAtDesc(vehicleId)).thenReturn(List.of(newer, older));

        var history = incidentQueryService.handle(new GetIncidentsByVehicleIdQuery(vehicleId));

        assertThat(history).containsExactly(newer, older);
    }

    @Test
    void givesAnEmptyHistoryForAVehicleWithoutIncidents() {
        when(incidentRepository.findAllByVehicleIdOrderByReportedAtDesc(vehicleId)).thenReturn(List.of());

        assertThat(incidentQueryService.handle(new GetIncidentsByVehicleIdQuery(vehicleId))).isEmpty();
    }
}
