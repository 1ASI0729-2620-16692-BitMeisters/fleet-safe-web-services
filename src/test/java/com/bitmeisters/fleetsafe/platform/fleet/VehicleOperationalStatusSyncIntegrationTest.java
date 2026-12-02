package com.bitmeisters.fleetsafe.platform.fleet;

import com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices.EvaluationCommandService;
import com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices.EvaluationRuleCommandService;
import com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices.OperationalAuthorizationCommandService;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.commands.DefineEvaluationRuleCommand;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.commands.EvaluateInspectionCommand;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.commands.LiftBlockCommand;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionItemId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionResultId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionResultSnapshot;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.ResultValue;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.RuleImpact;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.RuleName;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.aggregates.Vehicle;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.commands.RegisterVehicleCommand;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.FleetId;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.LoadCapacity;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.ManufacturingYear;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.Plate;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleBrand;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleModel;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleStatus;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleType;
import com.bitmeisters.fleetsafe.platform.fleet.domain.repositories.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class VehicleOperationalStatusSyncIntegrationTest {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private EvaluationRuleCommandService evaluationRuleCommandService;

    @Autowired
    private EvaluationCommandService evaluationCommandService;

    @Autowired
    private OperationalAuthorizationCommandService operationalAuthorizationCommandService;

    @Test
    void theVehicleFollowsItsEvaluationAndTheLiftOfItsBlock() {
        var vehicle = vehicleRepository.save(new Vehicle(new RegisterVehicleCommand(
                new CompanyId(UUID.randomUUID()), new FleetId(UUID.randomUUID()), new Plate("QZX-987"),
                new VehicleBrand("Volvo"), new VehicleModel("FH 540"), new ManufacturingYear(2024),
                VehicleType.LARGE, new LoadCapacity(new BigDecimal("30000")))));
        var vehicleId = new VehicleId(vehicle.getId());
        var evaluatedVehicle = new com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId(vehicle.getId());
        var brakes = new InspectionItemId(UUID.randomUUID());
        evaluationRuleCommandService.handle(new DefineEvaluationRuleCommand(
                brakes, new RuleName("Failed brakes block the vehicle"), ResultValue.FAIL, RuleImpact.BLOCKING, null));

        evaluationCommandService.handle(new EvaluateInspectionCommand(new InspectionId(UUID.randomUUID()), evaluatedVehicle,
                List.of(new InspectionResultSnapshot(new InspectionResultId(UUID.randomUUID()), brakes, ResultValue.FAIL)), null));

        assertThat(statusOf(vehicleId)).isEqualTo(VehicleStatus.NOT_ENABLED);

        operationalAuthorizationCommandService.handle(
                new LiftBlockCommand(evaluatedVehicle, "Repair verified", UUID.randomUUID()));

        assertThat(statusOf(vehicleId)).isEqualTo(VehicleStatus.ENABLED);
    }

    private VehicleStatus statusOf(VehicleId vehicleId) {
        return vehicleRepository.findById(vehicleId).orElseThrow().getCurrentStatus();
    }
}
