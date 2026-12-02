package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Response resource representing a plan of the catalog, priced per vehicle and per month.")
public record PlanResource(
        @Schema(description = "Identifier of the plan", example = "PREMIUM", allowableValues = {"FREE", "PREMIUM", "ENTERPRISE"})
        String code,
        @Schema(description = "Price of each vehicle per month; null when it is agreed with sales", example = "15.00")
        BigDecimal monthlyPricePerVehicle,
        @Schema(description = "ISO 4217 code of the price", example = "PEN")
        String currency,
        @Schema(description = "Vehicles the plan covers at most; null when it has no limit", example = "50")
        Integer maxVehicles,
        @Schema(description = "Whether an administrator can subscribe without contacting sales", example = "true")
        boolean selfService,
        @Schema(description = "Features the plan includes, to be translated by the client",
                example = "[\"PRE_OPERATIONAL_INSPECTION\", \"INCIDENT_MANAGEMENT\"]")
        List<String> features) {}
