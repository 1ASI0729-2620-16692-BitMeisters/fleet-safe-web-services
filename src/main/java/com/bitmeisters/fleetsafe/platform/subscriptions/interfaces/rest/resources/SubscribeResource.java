package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
        String planCode) {}
