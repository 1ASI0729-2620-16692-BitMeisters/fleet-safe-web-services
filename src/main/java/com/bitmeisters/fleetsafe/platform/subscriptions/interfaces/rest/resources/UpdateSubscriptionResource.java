package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Request resource used to change the status of a subscription.")
public record UpdateSubscriptionResource(
        @Schema(
                description = "New status of the subscription. Only CANCELLED is accepted",
                example = "CANCELLED",
                allowableValues = {"CANCELLED"},
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "{subscription.error.status.required}")
        @Pattern(regexp = "CANCELLED", message = "{subscription.error.status.pattern}")
        String status) {}
