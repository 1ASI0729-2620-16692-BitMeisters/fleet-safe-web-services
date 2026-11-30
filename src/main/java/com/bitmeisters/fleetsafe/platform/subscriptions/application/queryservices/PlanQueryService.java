package com.bitmeisters.fleetsafe.platform.subscriptions.application.queryservices;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.queries.GetPlansQuery;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Plan;

import java.util.List;

public interface PlanQueryService {

    List<Plan> handle(GetPlansQuery query);
}
