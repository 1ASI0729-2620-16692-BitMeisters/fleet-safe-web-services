package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.EvaluatedInspection;
import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.resources.EvaluatedInspectionResource;

public class EvaluatedInspectionResourceFromEntityAssembler {

    public static EvaluatedInspectionResource toResourceFromEntity(EvaluatedInspection entity) {
        return new EvaluatedInspectionResource(
                entity.inspectionId().value(),
                entity.evaluationId(),
                entity.status().name(),
                entity.evaluatedAt());
    }
}
