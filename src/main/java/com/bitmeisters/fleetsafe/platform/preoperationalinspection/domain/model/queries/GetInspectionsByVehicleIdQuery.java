package com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.queries;

import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.VehicleId;

import java.time.Instant;

/**
 * Query to retrieve inspections performed on a specific vehicle, optionally within a period.
 *
 * <p>
 * The period compares with the moment each inspection started. Both ends are included and either
 * of them can be left open.
 * </p>
 */
public record GetInspectionsByVehicleIdQuery(VehicleId vehicleId, Instant from, Instant to) {

    private static final Instant EARLIEST = Instant.EPOCH;
    private static final Instant LATEST = Instant.parse("9999-12-31T23:59:59Z");

    public GetInspectionsByVehicleIdQuery {
        if (vehicleId == null) {
            throw new IllegalArgumentException("inspection.error.vehicle-id.required");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("inspection.error.period.invalid");
        }
    }

    public GetInspectionsByVehicleIdQuery(VehicleId vehicleId) {
        this(vehicleId, null, null);
    }

    /**
     * Tells whether the query narrows the inspections to a period.
     *
     * @return true when the start or the end of the period is set
     */
    public boolean hasPeriod() {
        return from != null || to != null;
    }

    /**
     * Gives the start of the period, the earliest possible moment when it is open.
     *
     * @return the start of the period
     */
    public Instant periodStart() {
        return from == null ? EARLIEST : from;
    }

    /**
     * Gives the end of the period, the latest possible moment when it is open.
     *
     * @return the end of the period
     */
    public Instant periodEnd() {
        return to == null ? LATEST : to;
    }
}
