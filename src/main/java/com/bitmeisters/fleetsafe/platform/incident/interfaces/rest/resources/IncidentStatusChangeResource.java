package com.bitmeisters.fleetsafe.platform.incident.interfaces.rest.resources;

import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentStatus;

import java.time.Instant;
import java.util.UUID;

public record IncidentStatusChangeResource(
        UUID id,
        UUID incidentId,
        IncidentStatus fromStatus,
        IncidentStatus toStatus,
        UUID changedBy,
        String changedByName,
        Instant changedAt
) {
}