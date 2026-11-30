package com.bitmeisters.fleetsafe.platform.subscriptions.application.queryservices;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.queries.GetCurrentSubscriptionByCompanyIdQuery;

import java.util.Optional;

public interface SubscriptionQueryService {

    Optional<Subscription> handle(GetCurrentSubscriptionByCompanyIdQuery query);
}
