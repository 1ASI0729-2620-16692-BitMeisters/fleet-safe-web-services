package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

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
        Integer vehicles) {}
