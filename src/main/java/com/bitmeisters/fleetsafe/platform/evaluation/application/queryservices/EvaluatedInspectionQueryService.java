package com.bitmeisters.fleetsafe.platform.evaluation.application.queryservices;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries.GetEvaluatedInspectionsByVehicleIdQuery;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.EvaluatedInspection;

import java.util.List;

public interface EvaluatedInspectionQueryService {

    List<EvaluatedInspection> handle(GetEvaluatedInspectionsByVehicleIdQuery query);
}
