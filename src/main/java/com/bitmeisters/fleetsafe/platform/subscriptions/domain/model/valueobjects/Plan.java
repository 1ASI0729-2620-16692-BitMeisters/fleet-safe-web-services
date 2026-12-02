package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects;

import java.math.BigDecimal;
import java.util.List;

/**
 * A plan of the catalog with what it includes. Plans are priced per vehicle and per month.
 *
 * @param code                    identifier of the plan
 * @param monthlyPricePerVehicle  price of each vehicle per month, or null when it is agreed with sales
 * @param currency                ISO 4217 code of the price
 * @param maxVehicles             vehicles the plan covers at most, or null when it has no limit
 * @param selfService             whether an administrator can subscribe without contacting sales
 * @param features                features the plan includes
 */
public record Plan(PlanCode code, BigDecimal monthlyPricePerVehicle, String currency, Integer maxVehicles,
                   boolean selfService, List<PlanFeature> features) {

    public Plan {
        if (code == null) throw new IllegalArgumentException("subscription.error.plan-code.required");
        features = features == null ? List.of() : List.copyOf(features);
    }

    public boolean isFree() {
        return monthlyPricePerVehicle != null && monthlyPricePerVehicle.signum() == 0;
    }

    public boolean covers(int vehicles) {
        return maxVehicles == null || vehicles <= maxVehicles;
    }

    /**
     * Price per month of the given number of vehicles, or null when the price is agreed with sales.
     */
    public BigDecimal monthlyTotalFor(int vehicles) {
        return monthlyPricePerVehicle == null ? null : monthlyPricePerVehicle.multiply(BigDecimal.valueOf(vehicles));
    }
}
