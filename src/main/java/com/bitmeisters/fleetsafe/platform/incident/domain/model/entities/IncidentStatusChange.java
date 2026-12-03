package com.bitmeisters.fleetsafe.platform.incident.domain.model.entities;

import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentStatus;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class IncidentStatusChange {

    private UUID id;
    private UUID incidentId;
    private IncidentStatus fromStatus;
    private IncidentStatus toStatus;
    private UUID changedBy;
    private Instant changedAt;

    private IncidentStatusChange() {
    }

    public IncidentStatusChange(
            UUID incidentId,
            IncidentStatus fromStatus,
            IncidentStatus toStatus,
            UUID changedBy,
            Instant changedAt) {

        if (incidentId == null) {
            throw new IllegalArgumentException("incident.error.id.required");
        }
        if (fromStatus == null || toStatus == null) {
            throw new IllegalArgumentException("incident.error.status.invalid");
        }
        if (changedBy == null) {
            throw new IllegalArgumentException("incident.error.changed-by.required");
        }
        if (changedAt == null) {
            throw new IllegalArgumentException("incident.error.changed-at.required");
        }

        this.incidentId = incidentId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    public static IncidentStatusChange restore(
            UUID id,
            UUID incidentId,
            IncidentStatus fromStatus,
            IncidentStatus toStatus,
            UUID changedBy,
            Instant changedAt) {

        var change = new IncidentStatusChange();

        change.id = id;
        change.incidentId = incidentId;
        change.fromStatus = fromStatus;
        change.toStatus = toStatus;
        change.changedBy = changedBy;
        change.changedAt = changedAt;

        return change;
    }
}