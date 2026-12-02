package com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects;

public record IncidentCorrection(IncidentId incidentId, VehicleId vehicleId, boolean incidentOpen, boolean completed) {
    public IncidentCorrection {
        if (incidentId == null) throw new IllegalArgumentException("evaluation.error.incident-id.required");
        if (vehicleId == null) throw new IllegalArgumentException("evaluation.error.vehicle-id.required");
    }

    public boolean belongsTo(VehicleId vehicle){
        return vehicleId.equals(vehicle);
    }
}
