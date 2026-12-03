package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * What a company pays for a month of a paid plan: the plan, the vehicles it covers and their total.
 *
 * @param companyId company that pays
 * @param planCode  plan paid for
 * @param vehicles  vehicles the plan covers, at least one
 * @param amount    total of the month, with two decimals
 * @param currency  ISO 4217 code of the amount
 */
public record PaymentOrder(CompanyId companyId, PlanCode planCode, int vehicles, BigDecimal amount, String currency) {

    public PaymentOrder {
        if (companyId == null) throw new IllegalArgumentException("subscription.error.company-id.required");
        if (planCode == null) throw new IllegalArgumentException("subscription.error.plan-code.required");
        if (vehicles < 1) throw new IllegalArgumentException("subscription.error.vehicles.min");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("subscription.error.payment.amount.positive");
        if (currency == null || currency.isBlank()) throw new IllegalArgumentException("subscription.error.payment.currency.required");
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    /**
     * The month of the given plan for the given number of vehicles.
     */
    public static PaymentOrder of(CompanyId companyId, Plan plan, int vehicles) {
        return new PaymentOrder(companyId, plan.code(), vehicles, plan.monthlyTotalFor(vehicles), plan.currency());
    }
}
