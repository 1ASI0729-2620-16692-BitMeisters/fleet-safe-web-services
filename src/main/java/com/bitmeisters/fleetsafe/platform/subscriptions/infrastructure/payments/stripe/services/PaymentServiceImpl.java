package com.bitmeisters.fleetsafe.platform.subscriptions.infrastructure.payments.stripe.services;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Payment;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PaymentOrder;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;
import com.bitmeisters.fleetsafe.platform.subscriptions.infrastructure.payments.stripe.StripePaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Charges the paid plans through the Payment Intents API of Stripe. With a test key (sk_test_...) no real
 * money moves. The company, plan and vehicles of each payment travel in its metadata, so the platform can
 * check later what the payment was for.
 */
@Slf4j
@Service
public class PaymentServiceImpl implements StripePaymentService {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);
    private static final String COMPANY_ID = "company_id";
    private static final String PLAN_CODE = "plan_code";
    private static final String VEHICLES = "vehicles";
    private static final ParameterizedTypeReference<Map<String, Object>> PAYMENT_INTENT = new ParameterizedTypeReference<>() {
    };

    private final RestClient restClient;
    private final String secretKey;

    @Autowired
    public PaymentServiceImpl(@Value("${stripe.base-url}") String baseUrl,
                              @Value("${stripe.secret-key:}") String secretKey) {
        this(RestClient.builder().requestFactory(requestFactory()), baseUrl, secretKey);
    }

    PaymentServiceImpl(RestClient.Builder restClientBuilder, String baseUrl, String secretKey) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + secretKey)
                .build();
        this.secretKey = secretKey;
    }

    private static SimpleClientHttpRequestFactory requestFactory() {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(TIMEOUT);
        requestFactory.setReadTimeout(TIMEOUT);
        return requestFactory;
    }

    @Override
    public boolean isAvailable() {
        return StringUtils.hasText(secretKey);
    }

    @Override
    public Optional<Payment> create(PaymentOrder order) {
        if (!isAvailable()) {
            log.info("Payment skipped: STRIPE_SECRET_KEY is not set");
            return Optional.empty();
        }
        var form = new LinkedMultiValueMap<String, String>();
        form.add("amount", order.amount().movePointRight(2).toBigIntegerExact().toString());
        form.add("currency", order.currency().toLowerCase(Locale.ROOT));
        form.add("automatic_payment_methods[enabled]", "true");
        form.add("description", "FleetSafe %s plan, %d vehicles, 1 month".formatted(order.planCode(), order.vehicles()));
        form.add("metadata[" + COMPANY_ID + "]", order.companyId().value().toString());
        form.add("metadata[" + PLAN_CODE + "]", order.planCode().name());
        form.add("metadata[" + VEHICLES + "]", String.valueOf(order.vehicles()));
        try {
            var paymentIntent = restClient.post()
                    .uri("/v1/payment_intents")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(PAYMENT_INTENT);
            var payment = toPayment(paymentIntent);
            payment.ifPresent(created -> log.info("Payment created in Stripe: id={}", created.id()));
            return payment;
        } catch (RestClientException exception) {
            log.warn("Payment could not be created in Stripe: {}", exception.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public Optional<Payment> findById(String paymentId) {
        if (!isAvailable() || !StringUtils.hasText(paymentId)) return Optional.empty();
        try {
            return toPayment(restClient.get()
                    .uri("/v1/payment_intents/{id}", paymentId)
                    .retrieve()
                    .body(PAYMENT_INTENT));
        } catch (HttpClientErrorException.NotFound exception) {
            log.warn("Payment not found in Stripe: id={}", paymentId);
            return Optional.empty();
        } catch (RestClientException exception) {
            log.warn("Payment could not be read from Stripe: {}", exception.getMessage());
            return Optional.empty();
        }
    }

    private static Optional<Payment> toPayment(Map<String, Object> paymentIntent) {
        if (paymentIntent == null || !(paymentIntent.get("id") instanceof String id)) return Optional.empty();
        var clientSecret = paymentIntent.get("client_secret") instanceof String secret ? secret : null;
        var succeeded = "succeeded".equals(paymentIntent.get("status"));
        return Optional.of(new Payment(id, clientSecret, toOrder(paymentIntent), succeeded));
    }

    /**
     * What the payment was for, read from its amount, currency and metadata; null when any of them is missing.
     */
    private static PaymentOrder toOrder(Map<String, Object> paymentIntent) {
        try {
            if (!(paymentIntent.get("metadata") instanceof Map<?, ?> metadata)
                    || !(paymentIntent.get("amount") instanceof Number amount)
                    || !(paymentIntent.get("currency") instanceof String currency)) {
                return null;
            }
            return new PaymentOrder(
                    new CompanyId(UUID.fromString(String.valueOf(metadata.get(COMPANY_ID)))),
                    PlanCode.valueOf(String.valueOf(metadata.get(PLAN_CODE))),
                    Integer.parseInt(String.valueOf(metadata.get(VEHICLES))),
                    BigDecimal.valueOf(amount.longValue(), 2),
                    currency.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
