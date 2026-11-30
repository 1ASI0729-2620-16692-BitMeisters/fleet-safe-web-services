package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.SubscribeCompanyCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.SubscriptionStatus;
import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubscriptionTest {

    private final CompanyId company = new CompanyId(UUID.randomUUID());

    private Subscription subscribeTo(PlanCode plan) {
        return new Subscription(new SubscribeCompanyCommand(company, plan, UUID.randomUUID()));
    }

    @Test
    void startsActive() {
        var subscription = subscribeTo(PlanCode.PREMIUM);

        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(subscription.belongsTo(company)).isTrue();
        assertThat(subscription.isFor(PlanCode.PREMIUM)).isTrue();
    }

    @Test
    void aPaidPlanRenewsOneMonthAfterItStarts() {
        var subscription = subscribeTo(PlanCode.PREMIUM);

        assertThat(subscription.getRenewsAt())
                .isEqualTo(subscription.getStartedAt().atZone(ZoneOffset.UTC).plusMonths(1).toInstant());
    }

    @Test
    void theFreePlanDoesNotRenew() {
        assertThat(subscribeTo(PlanCode.FREE).getRenewsAt()).isNull();
    }

    @Test
    void aCancelledSubscriptionNoLongerRenews() {
        var subscription = subscribeTo(PlanCode.PREMIUM);

        subscription.cancel();

        assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
        assertThat(subscription.getCancelledAt()).isNotNull();
        assertThat(subscription.getRenewsAt()).isNull();
    }

    @Test
    void cannotBeCancelledTwice() {
        var subscription = subscribeTo(PlanCode.PREMIUM);
        subscription.cancel();

        assertThatThrownBy(subscription::cancel).hasMessage("subscription.error.already-cancelled");
    }

    @Test
    void requiresThePlan() {
        assertThatThrownBy(() -> new SubscribeCompanyCommand(company, null, UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("subscription.error.plan-code.required");
    }
}
