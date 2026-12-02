package com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices;

import com.bitmeisters.fleetsafe.platform.shared.application.patterns.Result;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.CreateSubscriptionPaymentCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.SubscribeCompanyCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Payment;

public interface SubscriptionCommandService {

    Result<Payment, SubscriptionCommandFailure> handle(CreateSubscriptionPaymentCommand command);

    Result<Subscription, SubscriptionCommandFailure> handle(SubscribeCompanyCommand command);

    Result<Subscription, SubscriptionCommandFailure> handle(CancelSubscriptionCommand command);
}
