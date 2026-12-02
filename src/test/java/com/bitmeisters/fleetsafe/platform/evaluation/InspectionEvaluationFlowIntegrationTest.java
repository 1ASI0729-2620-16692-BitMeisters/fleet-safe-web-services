package com.bitmeisters.fleetsafe.platform.evaluation;

import com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices.EvaluationRuleCommandService;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.commands.DefineEvaluationRuleCommand;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionItemId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.ResultValue;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.RuleImpact;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.RuleName;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.repositories.EvaluationRepository;
import com.bitmeisters.fleetsafe.platform.iam.application.commandservices.UserCommandService;
import com.bitmeisters.fleetsafe.platform.iam.application.internal.outboundservices.tokens.TokenService;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.aggregates.User;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.commands.RegisterUserCommand;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.EmailAddress;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.PersonName;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.Role;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.application.commandservices.InspectionItemCommandService;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.commands.CreateInspectionItemCommand;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.ItemCategory;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.ItemCode;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.ItemName;
import com.bitmeisters.fleetsafe.platform.preoperationalinspection.domain.model.valueobjects.ItemSystem;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InspectionEvaluationFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserCommandService userCommandService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private InspectionItemCommandService inspectionItemCommandService;

    @Autowired
    private EvaluationRuleCommandService evaluationRuleCommandService;
    @Autowired
    private EvaluationRepository evaluationRepository;

    private String administratorToken;
    private UUID supervisorId;
    private String driverToken;
    private String supervisorToken;
    private UUID brakesItemId;
    private final UUID vehicleId = UUID.randomUUID();

    private String tokenFor(Role role) {
        User user = userCommandService.handle(new RegisterUserCommand(new CompanyId(UUID.randomUUID()),
                new EmailAddress(role.name().toLowerCase() + "-" + UUID.randomUUID() + "@andinos.pe"), "S3cure!pass",
                new PersonName("Rosa", "Quispe"), role)).success().orElseThrow();

        if (role == Role.FLEET_SUPERVISOR) {
            supervisorId = user.getId();
        }
        return "Bearer " + tokenService.generateToken(user);
    }

    @BeforeEach
    void setUp() {
        driverToken = tokenFor(Role.DRIVER);
        supervisorToken = tokenFor(Role.FLEET_SUPERVISOR);
        administratorToken = tokenFor(Role.ADMINISTRATOR);
        brakesItemId = inspectionItemCommandService.handle(new CreateInspectionItemCommand(new ItemCode("BRK-" + UUID.randomUUID().toString().substring(0, 6)),
                new ItemName("Service brakes"), "Pedal travel and response.", ItemCategory.SAFETY_COMPONENT, ItemSystem.BRAKES,
                true, false, 1)).success().orElseThrow().getId().value();
        evaluationRuleCommandService.handle(new DefineEvaluationRuleCommand(new InspectionItemId(brakesItemId),
                new RuleName("Failed brakes block the vehicle"), ResultValue.FAIL, RuleImpact.BLOCKING, null));
    }

    private String completeAnInspectionWithFailedBrakes() throws Exception {
        var inspection = mockMvc.perform(post("/api/v1/inspections").header("Authorization", driverToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"vehicleId\": \"" + vehicleId + "\", \"odometer\": 98210}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String inspectionId = JsonPath.read(inspection, "$.id");
        var result = mockMvc.perform(post("/api/v1/inspections/{id}/results", inspectionId).header("Authorization", driverToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"inspectionItemId\": \"" + brakesItemId + "\", \"result\": \"FAIL\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String resultId = JsonPath.read(result, "$.id");
        mockMvc.perform(post("/api/v1/inspections/{id}/observations", inspectionId)
                        .header("Authorization", driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resultId\": \"" + resultId + "\", \"description\": \"The brakes do not respond.\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(patch("/api/v1/inspections/{id}", inspectionId).header("Authorization", driverToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"COMPLETED\"}"))
                .andExpect(status().isOk());
        return inspectionId;
    }

    private String createIncident() throws Exception {
        var typeResponse = mockMvc.perform(
                        post("/api/v1/incident-types")
                                .header("Authorization", administratorToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"code\":\"MEC-" + UUID.randomUUID().toString().substring(0, 6)
                                        + "\",\"name\":\"Mechanical failure\","
                                        + "\"description\":\"Brake failure\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String typeId = JsonPath.read(typeResponse, "$.id");

        var incidentResponse = mockMvc.perform(
                        post("/api/v1/incidents")
                                .header("Authorization", supervisorToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"vehicleId\":\"" + vehicleId
                                        + "\",\"incidentTypeId\":\"" + typeId
                                        + "\",\"origin\":\"OPERATION\","
                                        + "\"description\":\"Brakes failed\","
                                        + "\"severity\":\"HIGH\","
                                        + "\"reportedBy\":\"" + supervisorId + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(incidentResponse, "$.id");
    }

    private void resolveIncident(String incidentId) throws Exception {
        var time = Instant.now().plusSeconds(60);

        mockMvc.perform(
                        patch("/api/v1/incidents/{id}", incidentId)
                                .header("Authorization", supervisorToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"status\":\"IN_REVIEW\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(
                        post("/api/v1/incidents/{id}/corrective-actions", incidentId)
                                .header("Authorization", supervisorToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"incidentId\":\"" + incidentId
                                        + "\",\"description\":\"Brake pads replaced\","
                                        + "\"performedBy\":\"" + supervisorId
                                        + "\",\"performedAt\":\"" + time + "\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(
                        patch("/api/v1/incidents/{id}", incidentId)
                                .header("Authorization", supervisorToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"status\":\"RESOLVED\","
                                        + "\"resolutionType\":\"REPAIRED\","
                                        + "\"resolvedAt\":\"" + time.plusSeconds(60) + "\"}"))
                .andExpect(status().isOk());
    }

    private String reevaluationBody(String incidentId) {
        return "{\"vehicleId\":\"" + vehicleId
                + "\",\"incidentId\":\"" + incidentId + "\"}";
    }

    @Test
    void aCompletedInspectionIsEvaluatedAndBlocksTheVehicle() throws Exception {
        completeAnInspectionWithFailedBrakes();

        mockMvc.perform(get("/api/v1/operational-statuses/{vehicleId}", vehicleId).header("Authorization", supervisorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NOT_ENABLED"));
    }

    @Test
    void anInspectionIsEvaluatedOnlyOnce() throws Exception {
        var inspectionId = completeAnInspectionWithFailedBrakes();

        mockMvc.perform(post("/api/v1/evaluations").header("Authorization", supervisorToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"inspectionId\": \"" + inspectionId + "\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void reportsAnInspectionThatIsNotCompleted() throws Exception {
        mockMvc.perform(post("/api/v1/evaluations").header("Authorization", supervisorToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"inspectionId\": \"" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("There is no completed inspection with this identifier."));
    }

    @Test
    void aDriverCannotEvaluateAnInspection() throws Exception {
        mockMvc.perform(post("/api/v1/evaluations").header("Authorization", driverToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"inspectionId\": \"" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsAnOpenIncidentInEnglishAndSpanish() throws Exception {
        completeAnInspectionWithFailedBrakes();
        var incidentId = createIncident();

        mockMvc.perform(post("/api/v1/reevaluations")
                        .header("Authorization", supervisorToken)
                        .header("Accept-Language", "en")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reevaluationBody(incidentId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "The incident is still open, so the vehicle cannot be reevaluated yet."));

        mockMvc.perform(post("/api/v1/reevaluations")
                        .header("Authorization", supervisorToken)
                        .header("Accept-Language", "es-419")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reevaluationBody(incidentId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "La incidencia sigue abierta, así que el vehículo aún no se puede reevaluar."));

        mockMvc.perform(get("/api/v1/authorizations")
                        .header("Authorization", supervisorToken)
                        .param("vehicleId", vehicleId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void aDriverCannotReevaluate() throws Exception {
        mockMvc.perform(post("/api/v1/reevaluations")
                        .header("Authorization", driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reevaluationBody(UUID.randomUUID().toString())))
                .andExpect(status().isForbidden());
    }

    @Test
    void aSupervisorCanReevaluateAndKeepThePreviousEvaluation() throws Exception {
        assertSuccessfulReevaluation(supervisorToken);
    }

    @Test
    void anAdministratorCanReevaluateAndKeepThePreviousEvaluation() throws Exception {
        assertSuccessfulReevaluation(administratorToken);
    }

    private void assertSuccessfulReevaluation(String token) throws Exception {
        completeAnInspectionWithFailedBrakes();
        var incidentId = createIncident();
        resolveIncident(incidentId);

        var previousResponse = mockMvc.perform(
                        get("/api/v1/operational-statuses/{vehicleId}", vehicleId)
                                .header("Authorization", supervisorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NOT_ENABLED"))
                .andReturn().getResponse().getContentAsString();

        String previousEvaluationId = JsonPath.read(previousResponse, "$.evaluationId");

        var newResponse = mockMvc.perform(post("/api/v1/reevaluations")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reevaluationBody(incidentId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vehicleId").value(vehicleId.toString()))
                .andExpect(jsonPath("$.isOverride").value(false))
                .andReturn().getResponse().getContentAsString();

        String newEvaluationId = JsonPath.read(newResponse, "$.evaluationId");

        assertThat(newEvaluationId).isNotEqualTo(previousEvaluationId);
        assertThat(evaluationRepository.findById(UUID.fromString(previousEvaluationId))).isPresent();
        assertThat(evaluationRepository.findById(UUID.fromString(newEvaluationId))).isPresent();

        mockMvc.perform(get("/api/v1/authorizations")
                        .header("Authorization", supervisorToken)
                        .param("vehicleId", vehicleId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
