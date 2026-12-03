package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;

import java.util.UUID;

/**
 * Starts the payment of a month of a paid plan. The administrator confirms it in the browser and then
 * subscribes the company with it.
 *
 * @param companyId   company that pays
 * @param planCode    paid plan chosen
 * @param vehicles    vehicles the plan will cover, at least one
 * @param requestedBy administrator who pays
 */
public record CreateSubscriptionPaymentCommand(CompanyId companyId, PlanCode planCode, int vehicles, UUID requestedBy) {

    public CreateSubscriptionPaymentCommand {
        if (companyId == null) throw new IllegalArgumentException("subscription.error.company-id.required");
        if (planCode == null) throw new IllegalArgumentException("subscription.error.plan-code.required");
        if (vehicles < 1) throw new IllegalArgumentException("subscription.error.vehicles.min");
        if (requestedBy == null) throw new IllegalArgumentException("subscription.error.subscribed-by.required");
    }
}
