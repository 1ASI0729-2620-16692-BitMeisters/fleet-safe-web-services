package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;

import java.util.UUID;

/**
 * Cancels a subscription of the company of the administrator.
 */
public record CancelSubscriptionCommand(UUID subscriptionId, CompanyId companyId) {

    public CancelSubscriptionCommand {
        if (subscriptionId == null) throw new IllegalArgumentException("subscription.error.id.required");
        if (companyId == null) throw new IllegalArgumentException("subscription.error.company-id.required");
    }
}
