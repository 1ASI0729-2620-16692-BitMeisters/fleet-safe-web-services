package com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.aggregates;

import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.DriverId;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.InspectionItemId;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.ItemCategory;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.ItemName;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.Odometer;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.ResultValue;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.VehicleId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InspectionTest {

    private Inspection inspectionWith(ResultValue... values) {
        var inspection = new Inspection(new VehicleId(UUID.randomUUID()), new DriverId(UUID.randomUUID()), new Odometer(125430));
        for (var value : values) {
            inspection.registerResult(new InspectionItemId(UUID.randomUUID()), new ItemName("Service brakes"),
                    ItemCategory.SAFETY_COMPONENT, value);
        }
        return inspection;
    }

    @Test
    void countsTheResultsOfEachCondition() {
        var inspection = inspectionWith(ResultValue.OK, ResultValue.OK, ResultValue.OK, ResultValue.OBSERVED, ResultValue.FAIL, ResultValue.FAIL);

        assertThat(inspection.countResults(ResultValue.OK)).isEqualTo(3);
        assertThat(inspection.countResults(ResultValue.OBSERVED)).isEqualTo(1);
        assertThat(inspection.countResults(ResultValue.FAIL)).isEqualTo(2);
    }

    @Test
    void countsNothingBeforeAnyResultIsRegistered() {
        var inspection = inspectionWith();

        assertThat(inspection.countResults(ResultValue.OK)).isZero();
        assertThat(inspection.countResults(ResultValue.OBSERVED)).isZero();
        assertThat(inspection.countResults(ResultValue.FAIL)).isZero();
    }
}
