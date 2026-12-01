package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.events;

import java.util.UUID;

/**
 * Tells other bounded contexts the operational status that Evaluation has just given to a vehicle.
 * The status is one of ENABLED, OBSERVED or NOT_ENABLED.
 */
public record VehicleOperationalStatusChangedIntegrationEvent(UUID vehicleId, String status) {
}
