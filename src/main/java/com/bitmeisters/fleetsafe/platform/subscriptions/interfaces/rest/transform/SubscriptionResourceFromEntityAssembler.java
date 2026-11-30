package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCatalog;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources.SubscriptionResource;

public class SubscriptionResourceFromEntityAssembler {

    public static SubscriptionResource toResourceFromEntity(Subscription entity) {
        return new SubscriptionResource(
                entity.getId(),
                entity.getCompanyId().value(),
                entity.getPlanCode().name(),
                entity.getVehicles(),
                entity.getMonthlyTotal(),
                PlanCatalog.CURRENCY,
                entity.getStatus().name(),
                entity.getStartedAt(),
                entity.getRenewsAt(),
                entity.getCancelledAt());
    }
}
