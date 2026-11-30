package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects;

import java.math.BigDecimal;
import java.util.List;

import static com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanFeature.ADVANCED_FOLLOW_UP;
import static com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanFeature.FLEET_REGISTRY;
import static com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanFeature.INCIDENT_MANAGEMENT;
import static com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanFeature.OPERATIONAL_STATUS;
import static com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanFeature.PRE_OPERATIONAL_INSPECTION;
import static com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanFeature.VEHICLE_DOCUMENTATION;

/**
 * The plans FleetSafe offers. Like the plans shown on the landing page, the catalog is fixed in the domain,
 * so it needs no table. Only the free plan has a price; the price of Premium and the vehicle limits of every
 * plan are still to be confirmed, so they are null.
 */
public final class PlanCatalog {

    public static final String CURRENCY = "PEN";

    private static final List<Plan> PLANS = List.of(
            new Plan(PlanCode.FREE, new BigDecimal("0.00"), CURRENCY, null, true,
                    List.of(PRE_OPERATIONAL_INSPECTION, FLEET_REGISTRY, OPERATIONAL_STATUS)),
            new Plan(PlanCode.PREMIUM, null, CURRENCY, null, true,
                    List.of(PRE_OPERATIONAL_INSPECTION, FLEET_REGISTRY, OPERATIONAL_STATUS,
                            ADVANCED_FOLLOW_UP, INCIDENT_MANAGEMENT, VEHICLE_DOCUMENTATION)),
            new Plan(PlanCode.ENTERPRISE, null, CURRENCY, null, false,
                    List.of(PlanFeature.values())));

    private PlanCatalog() {
    }

    public static List<Plan> all() {
        return PLANS;
    }

    public static Plan of(PlanCode code) {
        return PLANS.stream()
                .filter(plan -> plan.code() == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("subscription.error.plan-code.pattern"));
    }
}
