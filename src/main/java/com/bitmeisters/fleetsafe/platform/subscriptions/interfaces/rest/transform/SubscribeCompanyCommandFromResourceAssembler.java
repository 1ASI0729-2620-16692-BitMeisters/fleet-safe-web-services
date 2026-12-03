package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.SubscribeCompanyCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources.SubscribeResource;

import java.util.UUID;

public class SubscribeCompanyCommandFromResourceAssembler {

    public static SubscribeCompanyCommand toCommandFromResource(UUID companyId, UUID administratorId,
                                                                SubscribeResource resource) {
        return new SubscribeCompanyCommand(
                new CompanyId(companyId),
                PlanCode.valueOf(resource.planCode()),
                resource.vehicles(),
                administratorId,
                resource.paymentId());
    }
}
