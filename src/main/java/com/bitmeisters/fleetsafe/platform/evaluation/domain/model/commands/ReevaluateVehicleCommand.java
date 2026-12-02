package com.bitmeisters.fleetsafe.platform.evaluation.domain.model.commands;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.IncidentId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId;

import java.util.UUID;

public record ReevaluateVehicleCommand(VehicleId vehicleId, IncidentId incidentId, UUID requestedBy) {

    public ReevaluateVehicleCommand{
        if(vehicleId == null) throw new IllegalArgumentException("evaluation.error.vehicle-id.required");
        if(incidentId == null) throw new IllegalArgumentException("evaluation.error.incident-id.required");
        if(requestedBy == null) throw new IllegalArgumentException("evaluation.authorization.error.authorized-by.required");
    }
}
