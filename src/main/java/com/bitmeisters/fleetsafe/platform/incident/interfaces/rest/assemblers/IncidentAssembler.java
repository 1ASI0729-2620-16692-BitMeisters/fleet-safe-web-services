package com.bitmeisters.fleetsafe.platform.incident.interfaces.rest.assemblers;

import com.bitmeisters.fleetsafe.platform.incident.domain.model.aggregates.Incident;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.CorrectiveAction;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.IncidentFollowUp;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.Repair;
import com.bitmeisters.fleetsafe.platform.incident.interfaces.rest.resources.IncidentResource;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.IncidentStatusChange;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public class IncidentAssembler {

    private final CorrectiveActionAssembler correctiveActionAssembler;
    private final RepairAssembler repairAssembler;
    private final IncidentFollowUpAssembler incidentFollowUpAssembler;
    private final IncidentStatusChangeAssembler incidentStatusChangeAssembler;

    private final Function<UUID, String> nameOf;

    public IncidentAssembler(Function<UUID, String> nameOf, UnaryOperator<String> readUrlOf) {
        this.nameOf = nameOf;
        this.correctiveActionAssembler = new CorrectiveActionAssembler(nameOf, readUrlOf);
        this.repairAssembler = new RepairAssembler();
        this.incidentFollowUpAssembler = new IncidentFollowUpAssembler(nameOf);
        this.incidentStatusChangeAssembler = new IncidentStatusChangeAssembler(nameOf);
    }

    public IncidentResource toResourceFromEntity(
            Incident entity,
            List<CorrectiveAction> correctiveActions,
            List<Repair> repairs,
            List<IncidentFollowUp> followUps,
            List<IncidentStatusChange> statusChanges
    ) {
        return new IncidentResource(
                entity.getId(),
                entity.getVehicleId(),
                entity.getIncidentTypeId(),
                entity.getInspectionId(),
                entity.getOrigin(),
                entity.getDescription(),
                entity.getSeverity(),
                entity.getStatus(),
                entity.getReportedBy(),
                nameOf.apply(entity.getReportedBy()),
                entity.getReportedAt(),
                entity.getResolutionType(),
                entity.getResolvedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                correctiveActions.stream()
                        .map(correctiveActionAssembler::toResourceFromEntity)
                        .toList(),
                repairs.stream()
                        .map(repairAssembler::toResourceFromEntity)
                        .toList(),
                followUps.stream()
                        .map(incidentFollowUpAssembler::toResourceFromEntity)
                        .toList(),
                statusChanges.stream()
                        .map(incidentStatusChangeAssembler::toResourceFromEntity)
                .toList()
        );
    }
}