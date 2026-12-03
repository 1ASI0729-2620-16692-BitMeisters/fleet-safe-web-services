package com.bitmeisters.fleetsafe.platform.fleet.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.fleet.application.queryservices.FleetStatusReport;
import com.bitmeisters.fleetsafe.platform.fleet.interfaces.rest.resources.FleetStatusReportResource;

public class FleetStatusReportResourceFromEntityAssembler {

    public static FleetStatusReportResource toResourceFromEntity(FleetStatusReport report) {
        var counts = report.vehiclesByStatus();
        return new FleetStatusReportResource(
                report.fleetId(),
                report.totalVehicles(),
                new FleetStatusReportResource.VehiclesByStatusResource(
                        counts.enabled(), counts.observed(), counts.notEnabled()),
                report.notEnabledVehicles().stream()
                        .map(vehicle -> new FleetStatusReportResource.NotEnabledVehicleResource(
                                vehicle.vehicleId(), vehicle.plate(), vehicle.causes()))
                        .toList(),
                report.openIncidents().stream()
                        .map(vehicle -> new FleetStatusReportResource.VehicleOpenIncidentsResource(
                                vehicle.vehicleId(), vehicle.plate(), vehicle.incidents().size(),
                                vehicle.incidents().stream()
                                        .map(incident -> new FleetStatusReportResource.OpenIncidentResource(
                                                incident.incidentId(), incident.severity(), incident.status(),
                                                incident.description(), incident.reportedAt()))
                                        .toList()))
                        .toList(),
                report.documentAlerts().stream()
                        .map(vehicle -> new FleetStatusReportResource.VehicleDocumentAlertsResource(
                                vehicle.vehicleId(), vehicle.plate(),
                                vehicle.documents().stream()
                                        .map(document -> new FleetStatusReportResource.DocumentAlertResource(
                                                document.documentId(), document.documentType(), document.number(),
                                                document.expirationDate(), document.status()))
                                        .toList()))
                        .toList());
    }
}