package com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId;

public record GetVehicleStatusHistoryQuery(VehicleId vehicleId) {

    public GetVehicleStatusHistoryQuery {
        if (vehicleId == null) throw new IllegalArgumentException("evaluation.error.vehicle-id.required");
    }
}
