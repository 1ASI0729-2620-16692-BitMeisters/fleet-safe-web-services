package com.bitmeisters.fleetsafe.platform.subscriptions.application.internal.queryservices;

import com.bitmeisters.fleetsafe.platform.subscriptions.application.queryservices.SubscriptionQueryService;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.queries.GetCurrentSubscriptionByCompanyIdQuery;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.repositories.SubscriptionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class SubscriptionQueryServiceImpl implements SubscriptionQueryService {

    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionQueryServiceImpl(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public Optional<Subscription> handle(GetCurrentSubscriptionByCompanyIdQuery query) {
        var result = subscriptionRepository.findActiveByCompanyId(query.companyId());
        if (result.isEmpty()) log.debug("No active subscription for company: {}", query.companyId().value());
        return result;
    }
}
