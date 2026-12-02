package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Request resource used to start the payment of a month of a paid plan.")
public record CreateSubscriptionPaymentResource(
        @Schema(
                description = "Paid plan chosen. FREE has no cost and ENTERPRISE is agreed with sales",
                example = "PREMIUM",
                allowableValues = {"FREE", "PREMIUM", "ENTERPRISE"},
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "{subscription.error.plan-code.required}")
        @Pattern(regexp = "FREE|PREMIUM|ENTERPRISE", message = "{subscription.error.plan-code.pattern}")
        String planCode,
        @Schema(
                description = "Vehicles the plan will cover, up to the limit of the plan",
                example = "15",
                minimum = "1",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "{subscription.error.vehicles.required}")
        @Min(value = 1, message = "{subscription.error.vehicles.min}")
        Integer vehicles) {}
