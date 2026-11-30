package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Plan;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources.PlanResource;

public class PlanResourceFromValueObjectAssembler {

    public static PlanResource toResourceFromValueObject(Plan plan) {
        return new PlanResource(
                plan.code().name(),
                plan.monthlyPricePerVehicle(),
                plan.currency(),
                plan.maxVehicles(),
                plan.selfService(),
                plan.features().stream().map(Enum::name).toList());
    }
}
