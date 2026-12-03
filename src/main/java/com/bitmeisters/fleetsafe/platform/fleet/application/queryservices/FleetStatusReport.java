package com.bitmeisters.fleetsafe.platform.fleet.application.queryservices;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Read model of the status of a fleet. It is built on request and never stored.
 */
public record FleetStatusReport(
        UUID fleetId,
        int totalVehicles,
        VehiclesByStatus vehiclesByStatus,
        List<NotEnabledVehicle> notEnabledVehicles,
        List<VehicleOpenIncidents> openIncidents,
        List<VehicleDocumentAlerts> documentAlerts) {

    public record VehiclesByStatus(long enabled, long observed, long notEnabled) {
    }

    public record NotEnabledVehicle(UUID vehicleId, String plate, List<String> causes) {
    }

    public record VehicleOpenIncidents(UUID vehicleId, String plate, List<OpenIncident> incidents) {
    }

    public record OpenIncident(UUID incidentId, String severity, String status, String description, Instant reportedAt) {
    }

    public record VehicleDocumentAlerts(UUID vehicleId, String plate, List<DocumentAlert> documents) {
    }

    public record DocumentAlert(UUID documentId, String documentType, String number, LocalDate expirationDate,
                                String status) {
    }
}