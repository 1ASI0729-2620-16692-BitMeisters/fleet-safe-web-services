package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "Response resource representing the subscription of a company.")
public record SubscriptionResource(
        @Schema(description = "Persistent identifier", example = "7c1e2a4b-5d6f-4a8b-9c0d-1e2f3a4b5c6d")
        UUID id,
        @Schema(description = "Company that holds the subscription", example = "0b6a1c2d-3e4f-4a5b-8c7d-9e0f1a2b3c4d")
        UUID companyId,
        @Schema(description = "Plan of the subscription", example = "PREMIUM")
        String planCode,
        @Schema(description = "Vehicles the subscription covers", example = "15")
        int vehicles,
        @Schema(description = "Price per month: the price per vehicle of the plan times the vehicles", example = "225.00")
        BigDecimal monthlyTotal,
        @Schema(description = "ISO 4217 code of the price", example = "PEN")
        String currency,
        @Schema(description = "Status of the subscription", example = "ACTIVE", allowableValues = {"ACTIVE", "CANCELLED"})
        String status,
        @Schema(description = "When the subscription started", example = "2026-12-01T15:30:00Z")
        Instant startedAt,
        @Schema(description = "Next renewal; null for the free plan and for a cancelled subscription", example = "2027-01-01T15:30:00Z")
        Instant renewsAt,
        @Schema(description = "When the subscription was cancelled; null while it is active", example = "null")
        Instant cancelledAt) {}
