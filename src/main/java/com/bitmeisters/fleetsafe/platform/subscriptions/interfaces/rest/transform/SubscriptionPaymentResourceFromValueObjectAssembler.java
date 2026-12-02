package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Payment;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources.SubscriptionPaymentResource;

public class SubscriptionPaymentResourceFromValueObjectAssembler {

    public static SubscriptionPaymentResource toResourceFromValueObject(Payment payment) {
        var order = payment.order();
        return new SubscriptionPaymentResource(
                payment.id(),
                payment.clientSecret(),
                order.planCode().name(),
                order.vehicles(),
                order.amount(),
                order.currency());
    }
}
