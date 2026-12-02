package com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.queries;

import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.VehicleId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GetInspectionsByVehicleIdQueryTest {

    private final VehicleId vehicleId = new VehicleId(UUID.randomUUID());
    private final Instant start = Instant.parse("2026-12-01T05:00:00Z");
    private final Instant end = Instant.parse("2026-12-02T04:59:59Z");

    @Test
    void hasNoPeriodWhenOnlyTheVehicleIsGiven() {
        var query = new GetInspectionsByVehicleIdQuery(vehicleId);

        assertThat(query.hasPeriod()).isFalse();
    }

    @Test
    void keepsTheLimitsOfTheGivenPeriod() {
        var query = new GetInspectionsByVehicleIdQuery(vehicleId, start, end);

        assertThat(query.hasPeriod()).isTrue();
        assertThat(query.periodStart()).isEqualTo(start);
        assertThat(query.periodEnd()).isEqualTo(end);
    }

    @Test
    void leavesTheMissingLimitOpen() {
        var onlyFrom = new GetInspectionsByVehicleIdQuery(vehicleId, start, null);
        var onlyTo = new GetInspectionsByVehicleIdQuery(vehicleId, null, end);

        assertThat(onlyFrom.periodEnd()).isAfter(Instant.parse("2100-01-01T00:00:00Z"));
        assertThat(onlyTo.periodStart()).isBefore(Instant.parse("2000-01-01T00:00:00Z"));
    }

    @Test
    void acceptsAPeriodThatStartsAndEndsAtTheSameMoment() {
        var query = new GetInspectionsByVehicleIdQuery(vehicleId, start, start);

        assertThat(query.periodStart()).isEqualTo(query.periodEnd());
    }

    @Test
    void rejectsAPeriodThatStartsAfterItEnds() {
        assertThatThrownBy(() -> new GetInspectionsByVehicleIdQuery(vehicleId, end, start))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("inspection.error.period.invalid");
    }

    @Test
    void rejectsAMissingVehicle() {
        assertThatThrownBy(() -> new GetInspectionsByVehicleIdQuery(null, start, end))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("inspection.error.vehicle-id.required");
    }
}
