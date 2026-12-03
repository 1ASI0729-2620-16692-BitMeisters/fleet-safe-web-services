package com.bitmeisters.fleetsafe.platform.subscriptions.application.internal.outboundservices.payments;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Payment;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PaymentOrder;

import java.util.Optional;

/**
 * Payment gateway that charges the paid plans. The browser of the administrator confirms each payment
 * with the gateway; the platform creates it and checks it before subscribing the company.
 */
public interface PaymentService {

    /**
     * Whether the gateway is configured.
     */
    boolean isAvailable();

    /**
     * Creates a payment for the order, or returns empty when the gateway is not configured or does not answer.
     */
    Optional<Payment> create(PaymentOrder order);

    /**
     * Reads a payment created before, or returns empty when it does not exist or the gateway does not answer.
     */
    Optional<Payment> findById(String paymentId);
}
