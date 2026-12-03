package com.bitmeisters.fleetsafe.platform.fleet.interfaces.rest.resources;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response resource representing the status report of a fleet.")
public record FleetStatusReportResource(
        @Schema(description = "Fleet used as filter, null when the report covers every fleet", nullable = true)
        UUID fleetId,
        int totalVehicles,
        VehiclesByStatusResource vehiclesByStatus,
        List<NotEnabledVehicleResource> notEnabledVehicles,
        List<VehicleOpenIncidentsResource> openIncidents,
        List<VehicleDocumentAlertsResource> documentAlerts) {

    public record VehiclesByStatusResource(long enabled, long observed, long notEnabled) {
    }

    public record NotEnabledVehicleResource(UUID vehicleId, String plate, List<String> causes) {
    }

    public record VehicleOpenIncidentsResource(UUID vehicleId, String plate, int total,
                                               List<OpenIncidentResource> incidents) {
    }

    public record OpenIncidentResource(UUID id, String severity, String status, String description, Instant reportedAt) {
    }

    public record VehicleDocumentAlertsResource(UUID vehicleId, String plate, List<DocumentAlertResource> documents) {
    }

    public record DocumentAlertResource(UUID id, String documentType, String number, LocalDate expirationDate,
                                        String status) {
    }
}