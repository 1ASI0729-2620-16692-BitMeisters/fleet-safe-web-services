package com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects;

import java.time.Instant;
import java.util.UUID;

/**
 * A change of the operational status of a vehicle, as its status history shows it.
 *
 * @param authorizationId identifier of the operational authorization that set the status
 * @param inspectionId    inspection whose evaluation led to the change
 * @param origin          what changed the status
 * @param previousStatus  status before the change, empty for the first one of the vehicle
 * @param status          status after the change
 * @param reason          reason given when a block was lifted, empty otherwise
 * @param changedBy       user who made the change, empty when it was automatic
 * @param changedAt       moment of the change
 */
public record VehicleStatusChange(UUID authorizationId, InspectionId inspectionId, StatusChangeOrigin origin,
                                  AuthorizationStatus previousStatus, AuthorizationStatus status, String reason,
                                  UUID changedBy, Instant changedAt) {
}
