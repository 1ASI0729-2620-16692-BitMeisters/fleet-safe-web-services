package com.bitmeisters.fleetsafe.platform.incident.interfaces.acl;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface IncidentsContextFacade {
    Optional<IncidentCorrectionData> fetchIncidentCorrection(UUID incidentId);
    List<OpenIncidentData> fetchOpenIncidentsByVehicleId(UUID vehicleId);
}
