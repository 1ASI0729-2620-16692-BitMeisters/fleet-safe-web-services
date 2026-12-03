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
import com.bitmeisters.fleetsafe.platform.incident.domain.model.queries.GetIncidentsByVehicleIdQuery;
import com.bitmeisters.fleetsafe.platform.incident.interfaces.acl.OpenIncidentData;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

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
                        isOpen(incident),
                        isCorrected(incident)));
    }

    @Override
    public List<OpenIncidentData> fetchOpenIncidentsByVehicleId(UUID vehicleId) {
        return incidentQueryService.handle(new GetIncidentsByVehicleIdQuery(vehicleId)).stream()
                .filter(this::isOpen)
                .map(incident -> new OpenIncidentData(
                        incident.getId(),
                        incident.getSeverity().name(),
                        incident.getStatus().name(),
                        incident.getDescription(),
                        incident.getReportedAt()))
                .toList();
    }

    private boolean isOpen(Incident incident) {
        return incident.getStatus() != IncidentStatus.RESOLVED
                && incident.getStatus() != IncidentStatus.CLOSED;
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