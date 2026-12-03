package com.bitmeisters.fleetsafe.platform.incident.interfaces.acl;

import java.time.Instant;
import java.util.UUID;

public record OpenIncidentData(UUID incidentId, String severity, String status, String description, Instant reportedAt) {
}