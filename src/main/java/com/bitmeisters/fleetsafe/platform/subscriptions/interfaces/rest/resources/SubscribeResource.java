package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request resource used to subscribe the company of the administrator to a plan.")
public record SubscribeResource(
        @Schema(
                description = "Plan chosen. ENTERPRISE is agreed with sales and cannot be subscribed here",
                example = "PREMIUM",
                allowableValues = {"FREE", "PREMIUM", "ENTERPRISE"},
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "{subscription.error.plan-code.required}")
        @Pattern(regexp = "FREE|PREMIUM|ENTERPRISE", message = "{subscription.error.plan-code.pattern}")
        String planCode,
        @Schema(
                description = "Vehicles the subscription covers, up to the limit of the plan",
                example = "15",
                minimum = "1",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "{subscription.error.vehicles.required}")
        @Min(value = 1, message = "{subscription.error.vehicles.min}")
        Integer vehicles,
        @Schema(
                description = "Stripe payment of the first month, required for a paid plan once the browser confirmed it. "
                        + "The free plan does not need it",
                example = "pi_3QJx2bRxP0I0oMj11a2b3c4d")
        @Size(max = 255, message = "{subscription.error.payment-id.size}")
        String paymentId) {}
