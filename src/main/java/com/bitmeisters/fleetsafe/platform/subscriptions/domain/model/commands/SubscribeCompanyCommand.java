package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;

import java.util.UUID;

/**
 * Subscribes a company to a plan. A company has one active subscription; subscribing to another plan replaces it.
 *
 * @param companyId    company that subscribes
 * @param planCode     plan chosen
 * @param subscribedBy administrator who subscribes the company
 */
public record SubscribeCompanyCommand(CompanyId companyId, PlanCode planCode, UUID subscribedBy) {

    public SubscribeCompanyCommand {
        if (companyId == null) throw new IllegalArgumentException("subscription.error.company-id.required");
        if (planCode == null) throw new IllegalArgumentException("subscription.error.plan-code.required");
        if (subscribedBy == null) throw new IllegalArgumentException("subscription.error.subscribed-by.required");
    }
}
