package com.bitmeisters.fleetsafe.platform.fleet;

import com.bitmeisters.fleetsafe.platform.documentation.domain.model.aggregates.DocumentType;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.aggregates.VehicleDocument;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.commands.RegisterDocumentTypeCommand;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.commands.RegisterVehicleDocumentCommand;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.valueobjects.DocumentNumber;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.valueobjects.DocumentTypeCode;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.valueobjects.DocumentTypeId;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.valueobjects.DocumentTypeName;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.valueobjects.ValidityPeriod;
import com.bitmeisters.fleetsafe.platform.documentation.domain.repositories.DocumentTypeRepository;
import com.bitmeisters.fleetsafe.platform.documentation.domain.repositories.VehicleDocumentRepository;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.aggregates.Incident;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.aggregates.IncidentType;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.RegisterIncidentTypeCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.ReportIncidentCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentOrigin;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentSeverity;
import com.bitmeisters.fleetsafe.platform.incident.domain.repositories.IncidentRepository;
import com.bitmeisters.fleetsafe.platform.incident.domain.repositories.IncidentTypeRepository;
import com.bitmeisters.fleetsafe.platform.iam.application.commandservices.UserCommandService;
import com.bitmeisters.fleetsafe.platform.iam.application.internal.outboundservices.tokens.TokenService;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.commands.RegisterUserCommand;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.EmailAddress;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.PersonName;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.Role;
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
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.aggregates.Fleet;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.aggregates.Vehicle;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.commands.CreateFleetCommand;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.commands.RegisterVehicleCommand;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.FleetId;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.FleetName;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.LoadCapacity;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.ManufacturingYear;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.Plate;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleBrand;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleModel;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleType;
import com.bitmeisters.fleetsafe.platform.fleet.domain.repositories.FleetRepository;
import com.bitmeisters.fleetsafe.platform.fleet.domain.repositories.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FleetStatusReportIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserCommandService userCommandService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private FleetRepository fleetRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private EvaluationRuleCommandService evaluationRuleCommandService;

    @Autowired
    private EvaluationCommandService evaluationCommandService;

    @Autowired
    private IncidentTypeRepository incidentTypeRepository;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private DocumentTypeRepository documentTypeRepository;

    @Autowired
    private VehicleDocumentRepository vehicleDocumentRepository;

    private final UUID companyId = UUID.randomUUID();

    private String tokenOf(Role role) {
        var user = userCommandService.handle(new RegisterUserCommand(new CompanyId(companyId),
                new EmailAddress(role.name().toLowerCase() + "-" + UUID.randomUUID() + "@andinos.pe"), "S3cure!pass",
                new PersonName("Ana", "Quispe"), role)).success().orElseThrow();
        return "Bearer " + tokenService.generateToken(user);
    }

    @Test
    void reportsTheBlockedVehicleOfAFleetWithItsCause() throws Exception {
        var company = new com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.CompanyId(companyId);
        var fleet = fleetRepository.save(new Fleet(new CreateFleetCommand(company, new FleetName("North"), null)));
        var vehicle = vehicleRepository.save(new Vehicle(new RegisterVehicleCommand(
                company, new FleetId(fleet.getId()), new Plate("RPT-361"), new VehicleBrand("Volvo"),
                new VehicleModel("FH 540"), new ManufacturingYear(2024), VehicleType.LARGE,
                new LoadCapacity(new BigDecimal("30000")))));
        var brakes = new InspectionItemId(UUID.randomUUID());
        evaluationRuleCommandService.handle(new DefineEvaluationRuleCommand(
                brakes, new RuleName("Failed brakes block the vehicle"), ResultValue.FAIL, RuleImpact.BLOCKING, null));
        evaluationCommandService.handle(new EvaluateInspectionCommand(new InspectionId(UUID.randomUUID()),
                new com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId(vehicle.getId()),
                List.of(new InspectionResultSnapshot(new InspectionResultId(UUID.randomUUID()), brakes, ResultValue.FAIL)),
                null));

        mockMvc.perform(get("/api/v1/fleet-status-reports").param("fleetId", fleet.getId().toString())
                        .header("Authorization", tokenOf(Role.FLEET_SUPERVISOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVehicles").value(1))
                .andExpect(jsonPath("$.vehiclesByStatus.notEnabled").value(1))
                .andExpect(jsonPath("$.notEnabledVehicles[0].plate").value("RPT-361"))
                .andExpect(jsonPath("$.notEnabledVehicles[0].causes[0]").value("Failed brakes block the vehicle"))
                .andExpect(jsonPath("$.openIncidents", hasSize(0)))
                .andExpect(jsonPath("$.documentAlerts", hasSize(0)));
    }

    @Test
    void reportsTheOpenIncidentsAndTheExpiredDocumentsOfAVehicle() throws Exception {
        var company = new com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.CompanyId(companyId);
        var fleet = fleetRepository.save(new Fleet(new CreateFleetCommand(company, new FleetName("South"), null)));
        var vehicle = vehicleRepository.save(new Vehicle(new RegisterVehicleCommand(
                company, new FleetId(fleet.getId()), new Plate("RPT-362"), new VehicleBrand("Volvo"),
                new VehicleModel("FH 540"), new ManufacturingYear(2024), VehicleType.LARGE,
                new LoadCapacity(new BigDecimal("30000")))));
        var suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        var incidentType = incidentTypeRepository.save(new IncidentType(
                new RegisterIncidentTypeCommand("RPT-" + suffix, "Mechanical failure", "A part stopped working.")));
        incidentRepository.save(new Incident(new ReportIncidentCommand(vehicle.getId(), incidentType.getId(), null,
                IncidentOrigin.OPERATION, "The brakes make noise.", IncidentSeverity.HIGH, UUID.randomUUID())));
        var documentType = documentTypeRepository.save(new DocumentType(new RegisterDocumentTypeCommand(
                new DocumentTypeCode("RPT_" + suffix), new DocumentTypeName("Insurance " + suffix), null, true)));
        var today = LocalDate.now();
        vehicleDocumentRepository.save(new VehicleDocument(new RegisterVehicleDocumentCommand(
                new com.bitmeisters.fleetsafe.platform.documentation.domain.model.valueobjects.VehicleId(vehicle.getId()),
                new DocumentTypeId(documentType.getId()), new DocumentNumber("DOC-1"),
                new ValidityPeriod(today.minusYears(1), today.minusDays(5)), null), today));

        mockMvc.perform(get("/api/v1/fleet-status-reports").param("fleetId", fleet.getId().toString())
                        .header("Authorization", tokenOf(Role.ADMINISTRATOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openIncidents[0].total").value(1))
                .andExpect(jsonPath("$.openIncidents[0].incidents[0].status").value("REGISTERED"))
                .andExpect(jsonPath("$.documentAlerts[0].documents[0].documentType").value("Insurance " + suffix))
                .andExpect(jsonPath("$.documentAlerts[0].documents[0].status").value("EXPIRED"));
    }

    @Test
    void answersNotFoundForAFleetOfAnotherCompany() throws Exception {
        mockMvc.perform(get("/api/v1/fleet-status-reports").param("fleetId", UUID.randomUUID().toString())
                        .header("Authorization", tokenOf(Role.ADMINISTRATOR)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("The fleet does not exist in your company."));
    }

    @Test
    void forbidsTheReportToADriver() throws Exception {
        mockMvc.perform(get("/api/v1/fleet-status-reports").header("Authorization", tokenOf(Role.DRIVER)))
                .andExpect(status().isForbidden());
    }
}