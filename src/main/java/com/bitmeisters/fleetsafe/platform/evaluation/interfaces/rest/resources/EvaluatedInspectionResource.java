package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Response resource representing the operational status that the evaluation of an inspection gave to its vehicle.")
public record EvaluatedInspectionResource(
        @Schema(description = "Evaluated inspection", example = "6b5a4c3d-2e1f-4a0b-9c7d-7e6f5a4b3c2d")
        UUID inspectionId,
        @Schema(description = "Evaluation of the inspection", example = "2b4d6f8a-1c3e-4a5b-9c7d-6e5f4a3b2c1d")
        UUID evaluationId,
        @Schema(description = "Operational status that the evaluation gave to the vehicle", example = "OBSERVED",
                allowableValues = {"ENABLED", "OBSERVED", "NOT_ENABLED"})
        String status,
        @Schema(description = "When the inspection was evaluated", example = "2026-12-01T10:44:00Z")
        Instant evaluatedAt) {}
