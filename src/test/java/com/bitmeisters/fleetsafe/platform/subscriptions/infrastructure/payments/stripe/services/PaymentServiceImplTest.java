package com.bitmeisters.fleetsafe.platform.subscriptions.infrastructure.payments.stripe.services;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PaymentOrder;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCatalog;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class PaymentServiceImplTest {

    private final UUID company = UUID.randomUUID();
    private final PaymentOrder order = PaymentOrder.of(new CompanyId(company), PlanCatalog.of(PlanCode.PREMIUM), 5);
    private RestClient.Builder restClientBuilder;
    private MockRestServiceServer stripe;

    @BeforeEach
    void setUp() {
        restClientBuilder = RestClient.builder();
        stripe = MockRestServiceServer.bindTo(restClientBuilder).build();
    }

    private PaymentServiceImpl paymentService(String secretKey) {
        return new PaymentServiceImpl(restClientBuilder, "https://api.stripe.com", secretKey);
    }

    private String paymentIntent(String id, String status, Object metadata) {
        return """
                {"id": "%s", "client_secret": "%s_secret_abc", "status": "%s", "amount": 7500, "currency": "pen",
                 "metadata": %s}""".formatted(id, id, status, metadata);
    }

    private String metadataOf(UUID companyId, String plan, int vehicles) {
        return """
                {"company_id": "%s", "plan_code": "%s", "vehicles": "%d"}""".formatted(companyId, plan, vehicles);
    }

    @Test
    void createsAPaymentIntentWithTheOrderInItsMetadata() {
        stripe.expect(requestTo("https://api.stripe.com/v1/payment_intents"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer sk_test_123"))
                .andExpect(content().formDataContains(Map.of(
                        "amount", "7500",
                        "currency", "pen",
                        "automatic_payment_methods[enabled]", "true",
                        "metadata[company_id]", company.toString(),
                        "metadata[plan_code]", "PREMIUM",
                        "metadata[vehicles]", "5")))
                .andRespond(withSuccess(paymentIntent("pi_1", "requires_payment_method", metadataOf(company, "PREMIUM", 5)),
                        MediaType.APPLICATION_JSON));

        var payment = paymentService("sk_test_123").create(order);

        stripe.verify();
        assertThat(payment).get().satisfies(created -> {
            assertThat(created.id()).isEqualTo("pi_1");
            assertThat(created.clientSecret()).isEqualTo("pi_1_secret_abc");
            assertThat(created.order()).isEqualTo(order);
            assertThat(created.succeeded()).isFalse();
        });
    }

    @Test
    void readsAPaymentThatSucceededForTheOrder() {
        stripe.expect(requestTo("https://api.stripe.com/v1/payment_intents/pi_1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(paymentIntent("pi_1", "succeeded", metadataOf(company, "PREMIUM", 5)),
                        MediaType.APPLICATION_JSON));

        var payment = paymentService("sk_test_123").findById("pi_1");

        assertThat(payment).get().satisfies(found -> assertThat(found.confirms(order)).isTrue());
    }

    @Test
    void aPaymentForOtherVehiclesDoesNotConfirmTheOrder() {
        stripe.expect(requestTo("https://api.stripe.com/v1/payment_intents/pi_1"))
                .andRespond(withSuccess(paymentIntent("pi_1", "succeeded", metadataOf(company, "PREMIUM", 4)),
                        MediaType.APPLICATION_JSON));

        var payment = paymentService("sk_test_123").findById("pi_1");

        assertThat(payment).get().satisfies(found -> assertThat(found.confirms(order)).isFalse());
    }

    @Test
    void aPaymentNotMadeByFleetSafeDoesNotConfirmAnyOrder() {
        stripe.expect(requestTo("https://api.stripe.com/v1/payment_intents/pi_1"))
                .andRespond(withSuccess(paymentIntent("pi_1", "succeeded", "{}"), MediaType.APPLICATION_JSON));

        var payment = paymentService("sk_test_123").findById("pi_1");

        assertThat(payment).get().satisfies(found -> {
            assertThat(found.order()).isNull();
            assertThat(found.confirms(order)).isFalse();
        });
    }

    @Test
    void anUnknownPaymentIsNotFound() {
        stripe.expect(requestTo("https://api.stripe.com/v1/payment_intents/pi_missing"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(paymentService("sk_test_123").findById("pi_missing")).isEmpty();
    }

    @Test
    void anErrorOfStripeDoesNotCreateAPayment() {
        stripe.expect(requestTo("https://api.stripe.com/v1/payment_intents"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThat(paymentService("sk_test_123").create(order)).isEmpty();
    }

    @Test
    void withoutASecretKeyStripeIsNotCalled() {
        var paymentService = paymentService("");

        assertThat(paymentService.isAvailable()).isFalse();
        assertThat(paymentService.create(order)).isEmpty();
        assertThat(paymentService.findById("pi_1")).isEmpty();
        stripe.verify();
    }
}
