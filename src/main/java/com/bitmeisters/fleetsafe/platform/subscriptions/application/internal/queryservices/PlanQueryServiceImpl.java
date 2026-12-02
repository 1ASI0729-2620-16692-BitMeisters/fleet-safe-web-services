package com.bitmeisters.fleetsafe.platform.subscriptions.application.internal.queryservices;

import com.bitmeisters.fleetsafe.platform.subscriptions.application.queryservices.PlanQueryService;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.queries.GetPlansQuery;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Plan;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCatalog;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlanQueryServiceImpl implements PlanQueryService {

    @Override
    public List<Plan> handle(GetPlansQuery query) {
        return PlanCatalog.all();
    }
}
