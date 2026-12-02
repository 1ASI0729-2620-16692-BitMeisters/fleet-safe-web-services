package com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects;

import java.time.Instant;
import java.util.UUID;

/**
 * Operational status that the evaluation of an inspection gave to its vehicle.
 */
public record EvaluatedInspection(UUID evaluationId, InspectionId inspectionId, AuthorizationStatus status, Instant evaluatedAt) {
}
