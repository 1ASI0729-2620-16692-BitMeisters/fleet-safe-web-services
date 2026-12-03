package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;

import java.util.UUID;

/**
 * Subscribes a company to a plan. A company has one active subscription; subscribing again replaces it.
 *
 * @param companyId    company that subscribes
 * @param planCode     plan chosen
 * @param vehicles     vehicles the subscription covers, at least one
 * @param subscribedBy administrator who subscribes the company
 * @param paymentId    payment of the first month of a paid plan, or null for the free plan
 */
public record SubscribeCompanyCommand(CompanyId companyId, PlanCode planCode, int vehicles, UUID subscribedBy,
                                      String paymentId) {

    public SubscribeCompanyCommand {
        if (companyId == null) throw new IllegalArgumentException("subscription.error.company-id.required");
        if (planCode == null) throw new IllegalArgumentException("subscription.error.plan-code.required");
        if (vehicles < 1) throw new IllegalArgumentException("subscription.error.vehicles.min");
        if (subscribedBy == null) throw new IllegalArgumentException("subscription.error.subscribed-by.required");
        if (paymentId != null && paymentId.isBlank()) paymentId = null;
    }

    /**
     * Subscribes without a payment, as the free plan does.
     */
    public SubscribeCompanyCommand(CompanyId companyId, PlanCode planCode, int vehicles, UUID subscribedBy) {
        this(companyId, planCode, vehicles, subscribedBy, null);
    }
}
