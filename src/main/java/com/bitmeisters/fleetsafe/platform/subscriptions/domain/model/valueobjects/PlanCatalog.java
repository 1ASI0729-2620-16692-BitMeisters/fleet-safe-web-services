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
 * The plans FleetSafe offers, priced per active vehicle and per month. Like the plans shown on the landing
 * page, the catalog is fixed in the domain, so it needs no table. Enterprise is agreed with sales, so it has
 * neither price nor vehicle limit.
 */
public final class PlanCatalog {

    public static final String CURRENCY = "PEN";

    private static final List<Plan> PLANS = List.of(
            new Plan(PlanCode.FREE, new BigDecimal("0.00"), CURRENCY, 5, true,
                    List.of(PRE_OPERATIONAL_INSPECTION, FLEET_REGISTRY, OPERATIONAL_STATUS)),
            new Plan(PlanCode.PREMIUM, new BigDecimal("15.00"), CURRENCY, 50, true,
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
