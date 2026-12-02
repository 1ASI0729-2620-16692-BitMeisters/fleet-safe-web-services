package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest;

import com.bitmeisters.fleetsafe.platform.iam.application.commandservices.UserCommandService;
import com.bitmeisters.fleetsafe.platform.iam.application.internal.outboundservices.tokens.TokenService;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.aggregates.User;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.commands.RegisterUserCommand;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.EmailAddress;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.PersonName;
import com.bitmeisters.fleetsafe.platform.iam.domain.model.valueobjects.Role;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.internal.outboundservices.payments.PaymentService;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Payment;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PaymentOrder;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCatalog;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SubscriptionsControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserCommandService userCommandService;

    @Autowired
    private TokenService tokenService;

    @MockitoBean
    private PaymentService paymentService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UUID company = UUID.randomUUID();
    private String administrator;
    private String supervisor;

    private String bearer(Role role, UUID companyId) {
        User user = userCommandService.handle(new RegisterUserCommand(new CompanyId(companyId),
                new EmailAddress(role.name().toLowerCase() + "-" + UUID.randomUUID() + "@andinos.pe"), "S3cure!pass",
                new PersonName("Ana", "Quispe"), role)).success().orElseThrow();
        return "Bearer " + tokenService.generateToken(user);
    }

    @BeforeEach
    void signIn() {
        administrator = bearer(Role.ADMINISTRATOR, company);
        supervisor = bearer(Role.FLEET_SUPERVISOR, company);
        var premium = PaymentOrder.of(new com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId(company),
                PlanCatalog.of(PlanCode.PREMIUM), 5);
        when(paymentService.findById("pi_premium")).thenReturn(Optional.of(new Payment("pi_premium", null, premium, true)));
    }

    private String subscribe(String plan) throws Exception {
        var response = mockMvc.perform(post("/api/v1/subscriptions").header("Authorization", administrator)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"%s\", \"vehicles\": 5%s}".formatted(plan,
                                "FREE".equals(plan) ? "" : ", \"paymentId\": \"pi_premium\"")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.planCode").value(plan))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.companyId").value(company.toString()))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asText();
    }

    @Test
    void anyUserOfTheCompanyListsThePlans() throws Exception {
        mockMvc.perform(get("/api/v1/plans").header("Authorization", supervisor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[1].code").value("PREMIUM"))
                .andExpect(jsonPath("$[0].maxVehicles").value(5))
                .andExpect(jsonPath("$[1].monthlyPricePerVehicle").value(15.00))
                .andExpect(jsonPath("$[1].maxVehicles").value(50))
                .andExpect(jsonPath("$[2].monthlyPricePerVehicle").isEmpty())
                .andExpect(jsonPath("$[2].selfService").value(false));
    }

    @Test
    void anAdministratorSubscribesTheCompanyAndEveryUserSeesIt() throws Exception {
        subscribe("PREMIUM");

        mockMvc.perform(get("/api/v1/subscriptions/current").header("Authorization", supervisor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planCode").value("PREMIUM"))
                .andExpect(jsonPath("$.vehicles").value(5))
                .andExpect(jsonPath("$.monthlyTotal").value(75.00))
                .andExpect(jsonPath("$.currency").value("PEN"))
                .andExpect(jsonPath("$.renewsAt").isNotEmpty());
    }

    @Test
    void rejectsMoreVehiclesThanThePlanCoversInTheLanguageOfTheRequest() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions").header("Authorization", administrator).header("Accept-Language", "es-419")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"FREE\", \"vehicles\": 6}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("El plan no cubre tantos vehículos. Elige menos vehículos o un plan mayor."));
    }

    @Test
    void requiresTheNumberOfVehicles() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions").header("Authorization", administrator)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"PREMIUM\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changingThePlanReplacesTheCurrentSubscription() throws Exception {
        subscribe("FREE");
        subscribe("PREMIUM");

        mockMvc.perform(get("/api/v1/subscriptions/current").header("Authorization", administrator))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planCode").value("PREMIUM"));
    }

    @Test
    void rejectsSubscribingTwiceToTheSamePlan() throws Exception {
        subscribe("PREMIUM");

        mockMvc.perform(post("/api/v1/subscriptions").header("Authorization", administrator)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"PREMIUM\", \"vehicles\": 5}"))
                .andExpect(status().isConflict());
    }

    @Test
    void sendsTheEnterprisePlanToSalesInTheLanguageOfTheRequest() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions").header("Authorization", administrator).header("Accept-Language", "es-419")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"ENTERPRISE\", \"vehicles\": 5}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("El plan Enterprise se acuerda con ventas. Contacta a ventas para suscribirte."));
    }

    @Test
    void aSupervisorCannotSubscribeTheCompany() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions").header("Authorization", supervisor)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"PREMIUM\", \"vehicles\": 5}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsAnUnknownPlan() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions").header("Authorization", administrator)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"GOLD\", \"vehicles\": 5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anAdministratorCancelsTheSubscription() throws Exception {
        var id = subscribe("PREMIUM");

        mockMvc.perform(patch("/api/v1/subscriptions/{id}", id).header("Authorization", administrator)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"CANCELLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(patch("/api/v1/subscriptions/{id}", id).header("Authorization", administrator)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"CANCELLED\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/subscriptions/current").header("Authorization", administrator))
                .andExpect(status().isNotFound());
    }

    @Test
    void anAdministratorOfAnotherCompanyCannotCancelIt() throws Exception {
        var id = subscribe("PREMIUM");
        var otherAdministrator = bearer(Role.ADMINISTRATOR, UUID.randomUUID());

        mockMvc.perform(patch("/api/v1/subscriptions/{id}", id).header("Authorization", otherAdministrator)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"CANCELLED\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void aCompanyWithoutSubscriptionHasNoCurrentOne() throws Exception {
        mockMvc.perform(get("/api/v1/subscriptions/current").header("Authorization", supervisor))
                .andExpect(status().isNotFound());
    }
    @Test
    void anAdministratorStartsThePaymentOfAPaidPlan() throws Exception {
        var order = PaymentOrder.of(new com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId(company),
                PlanCatalog.of(PlanCode.PREMIUM), 15);
        when(paymentService.create(order)).thenReturn(Optional.of(new Payment("pi_new", "pi_new_secret_abc", order, false)));

        mockMvc.perform(post("/api/v1/subscription-payments").header("Authorization", administrator)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"PREMIUM\", \"vehicles\": 15}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("pi_new"))
                .andExpect(jsonPath("$.clientSecret").value("pi_new_secret_abc"))
                .andExpect(jsonPath("$.amount").value(225.00))
                .andExpect(jsonPath("$.currency").value("PEN"));
    }

    @Test
    void theFreePlanIsNotPaidInTheLanguageOfTheRequest() throws Exception {
        mockMvc.perform(post("/api/v1/subscription-payments").header("Authorization", administrator).header("Accept-Language", "es-419")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"FREE\", \"vehicles\": 3}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("El plan Free no tiene costo. Suscríbete a él sin pagar."));
    }

    @Test
    void aSupervisorCannotPayForAPlan() throws Exception {
        mockMvc.perform(post("/api/v1/subscription-payments").header("Authorization", supervisor)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"PREMIUM\", \"vehicles\": 5}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void aPaidPlanRequiresItsPaymentInTheLanguageOfTheRequest() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions").header("Authorization", administrator).header("Accept-Language", "es-419")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"PREMIUM\", \"vehicles\": 10}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Paga el primer mes del plan antes de suscribirte a él."));
    }

    @Test
    void rejectsAPaymentThatStripeDoesNotConfirm() throws Exception {
        when(paymentService.isAvailable()).thenReturn(true);

        mockMvc.perform(post("/api/v1/subscriptions").header("Authorization", administrator)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"PREMIUM\", \"vehicles\": 5, \"paymentId\": \"pi_unpaid\"}"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void aPaymentIsUsedForOneSubscriptionOnly() throws Exception {
        var id = subscribe("PREMIUM");
        mockMvc.perform(patch("/api/v1/subscriptions/{id}", id).header("Authorization", administrator)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"CANCELLED\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/subscriptions").header("Authorization", administrator)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"planCode\": \"PREMIUM\", \"vehicles\": 5, \"paymentId\": \"pi_premium\"}"))
                .andExpect(status().isConflict());
    }
}
