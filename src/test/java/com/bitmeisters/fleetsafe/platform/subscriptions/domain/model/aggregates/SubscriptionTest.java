package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.SubscribeCompanyCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCatalog;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.SubscriptionStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubscriptionTest {

    private final CompanyId company = new CompanyId(UUID.randomUUID());

    private Subscription subscribeTo(PlanCode plan, int vehicles) {
        return new Subscription(new SubscribeCompanyCommand(company, plan, vehicles, UUID.randomUUID()));
    }

    @Test
    void startsActive() {
        var subscription = subscribeTo(PlanCode.PREMIUM, 15);

        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(subscription.belongsTo(company)).isTrue();
        assertThat(subscription.matches(PlanCode.PREMIUM, 15)).isTrue();
        assertThat(subscription.matches(PlanCode.PREMIUM, 20)).isFalse();
    }

    @Test
    void costsThePricePerVehicleTimesItsVehicles() {
        assertThat(subscribeTo(PlanCode.PREMIUM, 15).getMonthlyTotal()).isEqualByComparingTo(new BigDecimal("225.00"));
        assertThat(subscribeTo(PlanCode.FREE, 5).getMonthlyTotal()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void aPaidPlanRenewsOneMonthAfterItStarts() {
        var subscription = subscribeTo(PlanCode.PREMIUM, 15);

        assertThat(subscription.getRenewsAt())
                .isEqualTo(subscription.getStartedAt().atZone(ZoneOffset.UTC).plusMonths(1).toInstant());
    }

    @Test
    void theFreePlanDoesNotRenew() {
        assertThat(subscribeTo(PlanCode.FREE, 3).getRenewsAt()).isNull();
    }

    @Test
    void aCancelledSubscriptionNoLongerRenews() {
        var subscription = subscribeTo(PlanCode.PREMIUM, 15);

        subscription.cancel();

        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
        assertThat(subscription.getCancelledAt()).isNotNull();
        assertThat(subscription.getRenewsAt()).isNull();
    }

    @Test
    void cannotBeCancelledTwice() {
        var subscription = subscribeTo(PlanCode.PREMIUM, 15);
        subscription.cancel();

        assertThatThrownBy(subscription::cancel).hasMessage("subscription.error.already-cancelled");
    }

    @Test
    void requiresThePlan() {
        assertThatThrownBy(() -> new SubscribeCompanyCommand(company, null, 1, UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("subscription.error.plan-code.required");
    }

    @Test
    void requiresAtLeastOneVehicle() {
        assertThatThrownBy(() -> new SubscribeCompanyCommand(company, PlanCode.FREE, 0, UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("subscription.error.vehicles.min");
    }

    @Test
    void eachPlanCoversUpToItsLimit() {
        assertThat(PlanCatalog.of(PlanCode.FREE).covers(5)).isTrue();
        assertThat(PlanCatalog.of(PlanCode.FREE).covers(6)).isFalse();
        assertThat(PlanCatalog.of(PlanCode.PREMIUM).covers(50)).isTrue();
        assertThat(PlanCatalog.of(PlanCode.PREMIUM).covers(51)).isFalse();
        assertThat(PlanCatalog.of(PlanCode.ENTERPRISE).covers(500)).isTrue();
    }
}
