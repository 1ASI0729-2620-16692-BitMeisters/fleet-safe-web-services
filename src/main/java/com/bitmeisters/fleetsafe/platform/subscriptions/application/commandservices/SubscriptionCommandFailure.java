package com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices;

public sealed interface SubscriptionCommandFailure
        permits SubscriptionCommandFailure.PlanRequiresSalesContact,
                SubscriptionCommandFailure.VehicleLimitExceeded,
                SubscriptionCommandFailure.AlreadySubscribed,
                SubscriptionCommandFailure.NotFound,
                SubscriptionCommandFailure.AlreadyCancelled,
                SubscriptionCommandFailure.PaymentNotRequired,
                SubscriptionCommandFailure.PaymentServiceUnavailable,
                SubscriptionCommandFailure.PaymentRequired,
                SubscriptionCommandFailure.PaymentNotConfirmed,
                SubscriptionCommandFailure.PaymentAlreadyUsed {

    String messageKey();

    record PlanRequiresSalesContact() implements SubscriptionCommandFailure {
        @Override
        public String messageKey() {
            return "subscription.error.plan-requires-sales-contact";
        }
    }

    record VehicleLimitExceeded() implements SubscriptionCommandFailure {
        @Override
        public String messageKey() {
            return "subscription.error.vehicle-limit-exceeded";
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

    record PaymentNotRequired() implements SubscriptionCommandFailure {
        @Override
        public String messageKey() {
            return "subscription.error.payment-not-required";
        }
    }

    record PaymentServiceUnavailable() implements SubscriptionCommandFailure {
        @Override
        public String messageKey() {
            return "subscription.error.payment-service-unavailable";
        }
    }

    record PaymentRequired() implements SubscriptionCommandFailure {
        @Override
        public String messageKey() {
            return "subscription.error.payment-required";
        }
    }

    record PaymentNotConfirmed() implements SubscriptionCommandFailure {
        @Override
        public String messageKey() {
            return "subscription.error.payment-not-confirmed";
        }
    }

    record PaymentAlreadyUsed() implements SubscriptionCommandFailure {
        @Override
        public String messageKey() {
            return "subscription.error.payment-already-used";
        }
    }
}
