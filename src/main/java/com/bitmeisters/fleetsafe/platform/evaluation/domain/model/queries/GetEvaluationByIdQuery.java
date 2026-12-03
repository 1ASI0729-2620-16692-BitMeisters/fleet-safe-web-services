package com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries;

import java.util.UUID;

public record GetEvaluationByIdQuery(UUID evaluationId) {

    public GetEvaluationByIdQuery {
        if (evaluationId == null) throw new IllegalArgumentException("evaluation.error.id.required");
    }
}