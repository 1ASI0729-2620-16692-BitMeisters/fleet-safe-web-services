package com.bitmeisters.fleetsafe.platform.incident;

import com.bitmeisters.fleetsafe.platform.iam.application.commandservices.UserCommandService;
import com.bitmeisters.fleetsafe.platform.iam.application.internal.outboundservices.tokens.TokenService;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.aggregates.User;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.commands.RegisterUserCommand;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.EmailAddress;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.PersonName;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.Role;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class IncidentHistoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserCommandService userCommandService;

    @Autowired
    private TokenService tokenService;

    private String administratorToken;
    private String supervisorToken;
    private UUID supervisorId;
    private final UUID vehicleId = UUID.randomUUID();

    private User register(Role role) {
        return userCommandService.handle(new RegisterUserCommand(new CompanyId(UUID.randomUUID()),
                new EmailAddress(role.name().toLowerCase() + "-" + UUID.randomUUID() + "@andinos.pe"), "S3cure!pass",
                new PersonName("Ana", "Quispe"), role)).success().orElseThrow();
    }

    @BeforeEach
    void setUp() {
        administratorToken = "Bearer " + tokenService.generateToken(register(Role.ADMINISTRATOR));
        var supervisor = register(Role.FLEET_SUPERVISOR);
        supervisorId = supervisor.getId();
        supervisorToken = "Bearer " + tokenService.generateToken(supervisor);
    }

    private String registerIncidentType() throws Exception {
        var response = mockMvc.perform(post("/api/v1/incident-types").header("Authorization", administratorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\": \"MEC-" + UUID.randomUUID().toString().substring(0, 6) + "\", \"name\": \"Mechanical failure\", \"description\": \"A part of the vehicle stopped working.\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    private String reportIncident(UUID vehicle, String incidentTypeId, String description) throws Exception {
        var response = mockMvc.perform(post("/api/v1/incidents").header("Authorization", supervisorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleId\": \"" + vehicle + "\", \"incidentTypeId\": \"" + incidentTypeId
                                + "\", \"origin\": \"OPERATION\", \"description\": \"" + description
                                + "\", \"severity\": \"HIGH\", \"reportedBy\": \"" + supervisorId + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    @Test
    void theHistoryOfAVehicleListsItsIncidentsFromTheLatestReport() throws Exception {
        var incidentTypeId = registerIncidentType();
        var olderIncident = reportIncident(vehicleId, incidentTypeId, "The brakes make noise.");
        Thread.sleep(20);
        var newerIncident = reportIncident(vehicleId, incidentTypeId, "A tire lost pressure.");
        reportIncident(UUID.randomUUID(), incidentTypeId, "The lights of another vehicle failed.");

        mockMvc.perform(get("/api/v1/incidents").param("vehicleId", vehicleId.toString())
                        .header("Authorization", supervisorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incidents", hasSize(2)))
                .andExpect(jsonPath("$.incidents[0].id").value(newerIncident))
                .andExpect(jsonPath("$.incidents[1].id").value(olderIncident))
                .andExpect(jsonPath("$.incidents[0].status").value("REGISTERED"))
                .andExpect(jsonPath("$.incidents[0].correctiveActions", hasSize(0)))
                .andExpect(jsonPath("$.incidents[0].repairs", hasSize(0)));
    }

    @Test
    void aVehicleWithoutIncidentsHasAnEmptyHistory() throws Exception {
        mockMvc.perform(get("/api/v1/incidents").param("vehicleId", UUID.randomUUID().toString())
                        .header("Authorization", supervisorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incidents", hasSize(0)));
    }
}
