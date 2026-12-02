package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "A payment started for a month of a paid plan. The browser confirms it with Stripe.js.")
public record SubscriptionPaymentResource(
        @Schema(description = "Identifier of the payment in Stripe; send it to subscribe once it is paid",
                example = "pi_3QJx2bRxP0I0oMj11a2b3c4d")
        String id,
        @Schema(description = "Secret the browser passes to Stripe.js to confirm the payment. Do not store it",
                example = "pi_3QJx2bRxP0I0oMj11a2b3c4d_secret_X9y8Z7")
        String clientSecret,
        @Schema(description = "Plan paid for", example = "PREMIUM")
        String planCode,
        @Schema(description = "Vehicles the plan will cover", example = "15")
        int vehicles,
        @Schema(description = "Total of the month: price per vehicle times the vehicles", example = "225.00")
        BigDecimal amount,
        @Schema(description = "ISO 4217 code of the amount", example = "PEN")
        String currency) {}
