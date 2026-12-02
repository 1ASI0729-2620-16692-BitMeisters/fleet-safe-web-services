package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.resources;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ReevaluateVehicleResource(
        @NotNull(message = "{evaluation.error.vehicle-id.required}")
        UUID vehicleId,

        @NotNull(message = "{evaluation.error.incident-id.required}")
        UUID incidentId
) {}