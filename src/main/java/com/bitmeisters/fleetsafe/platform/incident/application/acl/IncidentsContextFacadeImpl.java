package com.bitmeisters.fleetsafe.platform.incident.application.acl;

import com.bitmeisters.fleetsafe.platform.incident.application.queryservices.IncidentQueryService;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.aggregates.Incident;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.queries.GetCorrectiveActionsByIncidentIdQuery;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.queries.GetIncidentByIdQuery;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.queries.GetRepairsByIncidentIdQuery;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentStatus;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.RepairStatus;
import com.bitmeisters.fleetsafe.platform.incident.interfaces.acl.IncidentCorrectionData;
import com.bitmeisters.fleetsafe.platform.incident.interfaces.acl.IncidentsContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class IncidentsContextFacadeImpl implements IncidentsContextFacade {

    private final IncidentQueryService incidentQueryService;

    public IncidentsContextFacadeImpl(IncidentQueryService incidentQueryService) {
        this.incidentQueryService = incidentQueryService;
    }

    @Override
    public Optional<IncidentCorrectionData> fetchIncidentCorrection(UUID incidentId) {
        return incidentQueryService.handle(new GetIncidentByIdQuery(incidentId))
                .map(incident -> new IncidentCorrectionData(
                        incident.getId(),
                        incident.getVehicleId(),
                        incident.getStatus() != IncidentStatus.RESOLVED
                                && incident.getStatus() != IncidentStatus.CLOSED,
                        isCorrected(incident)));
    }

    private boolean isCorrected(Incident incident) {

        var repairCompleted = incidentQueryService
                .handle(new GetRepairsByIncidentIdQuery(incident.getId()))
                .stream()
                .anyMatch(repair -> repair.getStatus() == RepairStatus.COMPLETED);

        var correctiveActionRegistered = !incidentQueryService
                .handle(new GetCorrectiveActionsByIncidentIdQuery(incident.getId()))
                .isEmpty();

        return repairCompleted || correctiveActionRegistered;
    }
}