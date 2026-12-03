package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest;

import com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices.EvaluationCommandService;
import com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices.EvaluationRuleCommandService;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.commands.DefineEvaluationRuleCommand;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.commands.EvaluateInspectionCommand;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionItemId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionResultId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionResultSnapshot;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.ResultValue;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.RuleImpact;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.RuleName;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.iam.application.commandservices.UserCommandService;
import com.bitmeisters.fleetsafe.platform.iam.application.internal.outboundservices.tokens.TokenService;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.aggregates.User;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.commands.RegisterUserCommand;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.EmailAddress;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.PersonName;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StatusChangesControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserCommandService userCommandService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private EvaluationRuleCommandService evaluationRuleCommandService;

    @Autowired
    private EvaluationCommandService evaluationCommandService;

    private String supervisorToken;
    private String driverToken;
    private final UUID vehicle = UUID.randomUUID();
    private final UUID inspection = UUID.randomUUID();

    private String tokenFor(Role role) {
        User user = userCommandService.handle(new RegisterUserCommand(new CompanyId(UUID.randomUUID()),
                new EmailAddress(role.name().toLowerCase() + "-" + UUID.randomUUID() + "@andinos.pe"), "S3cure!pass",
                new PersonName("Ana", "Quispe"), role)).success().orElseThrow();
        return "Bearer " + tokenService.generateToken(user);
    }

    @BeforeEach
    void evaluateAnInspectionThatBlocksTheVehicle() {
        supervisorToken = tokenFor(Role.FLEET_SUPERVISOR);
        driverToken = tokenFor(Role.DRIVER);
        var brakes = new InspectionItemId(UUID.randomUUID());
        evaluationRuleCommandService.handle(new DefineEvaluationRuleCommand(brakes, new RuleName("Brakes"), ResultValue.FAIL, RuleImpact.BLOCKING, null));
        evaluationCommandService.handle(new EvaluateInspectionCommand(new InspectionId(inspection), new VehicleId(vehicle),
                List.of(new InspectionResultSnapshot(new InspectionResultId(UUID.randomUUID()), brakes, ResultValue.FAIL)), null));
    }

    @Test
    void theFirstChangeComesFromTheInspection() throws Exception {
        mockMvc.perform(get("/api/v1/status-changes").header("Authorization", supervisorToken).param("vehicleId", vehicle.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(hasSize(1)))
                .andExpect(jsonPath("$[0].origin").value("INSPECTION"))
                .andExpect(jsonPath("$[0].inspectionId").value(inspection.toString()))
                .andExpect(jsonPath("$[0].previousStatus").doesNotExist())
                .andExpect(jsonPath("$[0].status").value("NOT_ENABLED"));
    }

    @Test
    void liftingTheBlockIsTheLatestChangeWithItsReason() throws Exception {
        Thread.sleep(20);
        mockMvc.perform(post("/api/v1/block-lifts").header("Authorization", supervisorToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"vehicleId\": \"" + vehicle + "\", \"reason\": \"Urgent delivery\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/status-changes").header("Authorization", supervisorToken).param("vehicleId", vehicle.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(hasSize(2)))
                .andExpect(jsonPath("$[0].origin").value("BLOCK_LIFT"))
                .andExpect(jsonPath("$[0].previousStatus").value("NOT_ENABLED"))
                .andExpect(jsonPath("$[0].status").value("ENABLED"))
                .andExpect(jsonPath("$[0].reason").value("Urgent delivery"))
                .andExpect(jsonPath("$[1].origin").value("INSPECTION"));
    }

    @Test
    void listsNothingForAVehicleThatWasNeverEvaluated() throws Exception {
        mockMvc.perform(get("/api/v1/status-changes").header("Authorization", supervisorToken).param("vehicleId", UUID.randomUUID().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void aDriverCannotListTheStatusHistory() throws Exception {
        mockMvc.perform(get("/api/v1/status-changes").header("Authorization", driverToken).param("vehicleId", vehicle.toString()))
                .andExpect(status().isForbidden());
    }
}
