package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects;

import java.math.BigDecimal;
import java.util.List;

/**
 * A plan of the catalog with what it includes.
 *
 * @param code         identifier of the plan
 * @param monthlyPrice price per month, or null when it is agreed with sales
 * @param currency     ISO 4217 code of the price
 * @param maxVehicles  vehicles the company can register, or null when there is no limit
 * @param selfService  whether an administrator can subscribe without contacting sales
 * @param features     features the plan includes
 */
public record Plan(PlanCode code, BigDecimal monthlyPrice, String currency, Integer maxVehicles,
                   boolean selfService, List<PlanFeature> features) {

    public Plan {
        if (code == null) throw new IllegalArgumentException("subscription.error.plan-code.required");
        features = features == null ? List.of() : List.copyOf(features);
    }

    public boolean isFree() {
        return monthlyPrice != null && monthlyPrice.signum() == 0;
    }
}
