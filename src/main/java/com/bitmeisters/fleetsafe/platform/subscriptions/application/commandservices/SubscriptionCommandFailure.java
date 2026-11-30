package com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices;

public sealed interface SubscriptionCommandFailure
        permits SubscriptionCommandFailure.PlanRequiresSalesContact,
                SubscriptionCommandFailure.AlreadySubscribed,
                SubscriptionCommandFailure.NotFound,
                SubscriptionCommandFailure.AlreadyCancelled {

    String messageKey();

    record PlanRequiresSalesContact() implements SubscriptionCommandFailure {
        @Override
        public String messageKey() {
            return "subscription.error.plan-requires-sales-contact";
        }
    }

    record AlreadySubscribed() implements SubscriptionCommandFailure {
        @Override
        public String messageKey() {
            return "subscription.error.already-subscribed";
        }
    }

    record NotFound() implements SubscriptionCommandFailure {
        @Override
        public String messageKey() {
            return "subscription.error.not-found";
        }
    }

    record AlreadyCancelled() implements SubscriptionCommandFailure {
        @Override
        public String messageKey() {
            return "subscription.error.already-cancelled";
        }
    }
}
