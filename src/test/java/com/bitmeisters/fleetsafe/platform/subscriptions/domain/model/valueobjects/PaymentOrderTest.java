package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentOrderTest {

    private final CompanyId company = new CompanyId(UUID.randomUUID());

    @Test
    void chargesTheMonthOfThePlanForItsVehicles() {
        var order = PaymentOrder.of(company, PlanCatalog.of(PlanCode.PREMIUM), 20);

        assertThat(order.amount()).isEqualTo(new BigDecimal("300.00"));
        assertThat(order.currency()).isEqualTo("PEN");
    }

    @Test
    void theSameAmountWithAnotherScaleIsTheSameOrder() {
        var order = PaymentOrder.of(company, PlanCatalog.of(PlanCode.PREMIUM), 5);

        assertThat(new PaymentOrder(company, PlanCode.PREMIUM, 5, new BigDecimal("75"), "PEN")).isEqualTo(order);
    }

    @Test
    void theFreePlanHasNothingToCharge() {
        assertThatThrownBy(() -> PaymentOrder.of(company, PlanCatalog.of(PlanCode.FREE), 3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("subscription.error.payment.amount.positive");
    }

    @Test
    void onlyASucceededPaymentForTheSameOrderConfirmsIt() {
        var order = PaymentOrder.of(company, PlanCatalog.of(PlanCode.PREMIUM), 5);
        var otherVehicles = PaymentOrder.of(company, PlanCatalog.of(PlanCode.PREMIUM), 6);

        assertThat(new Payment("pi_1", null, order, true).confirms(order)).isTrue();
        assertThat(new Payment("pi_1", null, order, false).confirms(order)).isFalse();
        assertThat(new Payment("pi_1", null, otherVehicles, true).confirms(order)).isFalse();
        assertThat(new Payment("pi_1", null, null, true).confirms(order)).isFalse();
    }
}
