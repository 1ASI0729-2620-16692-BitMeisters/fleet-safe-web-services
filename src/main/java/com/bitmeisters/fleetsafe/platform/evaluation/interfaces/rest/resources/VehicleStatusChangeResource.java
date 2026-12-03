package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Response resource representing a change of the operational status of a vehicle.")
public record VehicleStatusChangeResource(
        @Schema(description = "Operational authorization that set the status", example = "7c1e2d3f-4a5b-4c6d-8e9f-0a1b2c3d4e5f")
        UUID authorizationId,
        @Schema(description = "Inspection whose evaluation led to the change", example = "6b5a4c3d-2e1f-4a0b-9c8d-7e6f5a4b3c2d")
        UUID inspectionId,
        @Schema(description = "What changed the status", example = "BLOCK_LIFT",
                allowableValues = {"INSPECTION", "REEVALUATION", "BLOCK_LIFT"})
        String origin,
        @Schema(description = "Status before the change, null for the first change of the vehicle", example = "NOT_ENABLED",
                allowableValues = {"ENABLED", "OBSERVED", "NOT_ENABLED"})
        String previousStatus,
        @Schema(description = "Status after the change", example = "ENABLED",
                allowableValues = {"ENABLED", "OBSERVED", "NOT_ENABLED"})
        String status,
        @Schema(description = "Reason given when a block was lifted, null otherwise", example = "Urgent delivery")
        String reason,
        @Schema(description = "User who made the change, null when it was automatic", example = "null")
        UUID changedBy,
        @Schema(description = "When the status changed", example = "2026-12-01T10:44:00Z")
        Instant changedAt) {}
