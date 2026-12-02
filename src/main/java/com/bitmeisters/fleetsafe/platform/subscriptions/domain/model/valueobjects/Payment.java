package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects;

/**
 * A payment made through the payment gateway for a paid plan.
 *
 * @param id           identifier of the payment in the gateway
 * @param clientSecret secret the browser of the administrator uses to confirm the payment; it is never stored
 * @param order        what the payment is for, or null when the gateway did not record it
 * @param succeeded    whether the payment was completed
 */
public record Payment(String id, String clientSecret, PaymentOrder order, boolean succeeded) {

    public Payment {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("subscription.error.payment-id.required");
    }

    /**
     * Whether the payment was completed for exactly this order: same company, plan, vehicles and amount.
     */
    public boolean confirms(PaymentOrder expected) {
        return succeeded && expected.equals(order);
    }
}
