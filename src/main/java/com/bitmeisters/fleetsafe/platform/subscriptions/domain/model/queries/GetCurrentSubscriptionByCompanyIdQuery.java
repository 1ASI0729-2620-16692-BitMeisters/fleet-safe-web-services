package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.queries;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;

public record GetCurrentSubscriptionByCompanyIdQuery(CompanyId companyId) {

    public GetCurrentSubscriptionByCompanyIdQuery {
        if (companyId == null) throw new IllegalArgumentException("subscription.error.company-id.required");
    }
}
