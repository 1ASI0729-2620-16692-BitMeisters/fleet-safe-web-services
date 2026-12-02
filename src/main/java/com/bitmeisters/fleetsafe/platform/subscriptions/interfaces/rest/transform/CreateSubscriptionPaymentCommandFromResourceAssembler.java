package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.CreateSubscriptionPaymentCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources.CreateSubscriptionPaymentResource;

import java.util.UUID;

public class CreateSubscriptionPaymentCommandFromResourceAssembler {

    public static CreateSubscriptionPaymentCommand toCommandFromResource(UUID companyId, UUID administratorId,
                                                                         CreateSubscriptionPaymentResource resource) {
        return new CreateSubscriptionPaymentCommand(
                new CompanyId(companyId),
                PlanCode.valueOf(resource.planCode()),
                resource.vehicles(),
                administratorId);
    }
}
