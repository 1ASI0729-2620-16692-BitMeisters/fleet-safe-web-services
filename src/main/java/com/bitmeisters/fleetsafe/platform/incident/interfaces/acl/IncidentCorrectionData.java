package com.bitmeisters.fleetsafe.platform.incident.interfaces.acl;

import java.util.UUID;

public record IncidentCorrectionData(UUID incidentId, UUID vehicleId, boolean incidentOpen, boolean correctionCompleted) {
}
