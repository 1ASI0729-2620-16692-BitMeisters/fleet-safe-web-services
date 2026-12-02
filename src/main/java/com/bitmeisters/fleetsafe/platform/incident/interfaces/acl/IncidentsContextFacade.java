package com.bitmeisters.fleetsafe.platform.incident.interfaces.acl;

import java.util.Optional;
import java.util.UUID;

public interface IncidentsContextFacade {
    Optional<IncidentCorrectionData> fetchIncidentCorrection(UUID incidentId);
}
