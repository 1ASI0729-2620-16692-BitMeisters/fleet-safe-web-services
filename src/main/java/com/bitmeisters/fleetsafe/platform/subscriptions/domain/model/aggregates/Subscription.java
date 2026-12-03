package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates;

import com.bitmeisters.fleetsafe.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.bitmeisters.fleetsafe.platform.shared.domain.model.valueobjects.Timestamps;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.SubscribeCompanyCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCatalog;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.SubscriptionStatus;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

/**
 * The plan a company is subscribed to and the vehicles it covers. A paid plan renews every month;
 * the free plan does not renew. A paid plan keeps the payment of its first month.
 */
@Getter
public class Subscription extends AbstractDomainAggregateRoot<Subscription> {

    private UUID id;
    private CompanyId companyId;
    private PlanCode planCode;
    private int vehicles;
    private SubscriptionStatus status;
    private Instant startedAt;
    private Instant renewsAt;
    private Instant cancelledAt;
    private UUID subscribedBy;
    private String paymentId;
    private Instant createdAt;
    private Instant updatedAt;

    private Subscription() {
    }

    public Subscription(SubscribeCompanyCommand command) {
        this.companyId = command.companyId();
        this.planCode = command.planCode();
        this.vehicles = command.vehicles();
        this.subscribedBy = command.subscribedBy();
        this.status = SubscriptionStatus.ACTIVE;
        this.startedAt = Timestamps.now();
        this.renewsAt = PlanCatalog.of(planCode).isFree()
                ? null
                : startedAt.atZone(ZoneOffset.UTC).plusMonths(1).toInstant();
        this.paymentId = PlanCatalog.of(planCode).isFree() ? null : command.paymentId();
    }

    public static Subscription restore(UUID id, CompanyId companyId, PlanCode planCode, int vehicles,
                                       SubscriptionStatus status, Instant startedAt, Instant renewsAt,
                                       Instant cancelledAt, UUID subscribedBy, String paymentId,
                                       Instant createdAt, Instant updatedAt) {
        var subscription = new Subscription();
        subscription.id = id;
        subscription.companyId = companyId;
        subscription.planCode = planCode;
        subscription.vehicles = vehicles;
        subscription.status = status;
        subscription.startedAt = startedAt;
        subscription.renewsAt = renewsAt;
        subscription.cancelledAt = cancelledAt;
        subscription.subscribedBy = subscribedBy;
        subscription.paymentId = paymentId;
        subscription.createdAt = createdAt;
        subscription.updatedAt = updatedAt;
        return subscription;
    }

    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE;
    }

    public boolean belongsTo(CompanyId companyId) {
        return this.companyId.equals(companyId);
    }

    /**
     * Whether the subscription already has this plan and covers this number of vehicles.
     */
    public boolean matches(PlanCode planCode, int vehicles) {
        return this.planCode == planCode && this.vehicles == vehicles;
    }

    /**
     * Price per month of the subscription: the price per vehicle of its plan times its vehicles.
     */
    public BigDecimal getMonthlyTotal() {
        return PlanCatalog.of(planCode).monthlyTotalFor(vehicles);
    }

    /**
     * Ends the subscription, which no longer renews. The command service checks that it is active first.
     */
    public void cancel() {
        if (!isActive()) {
            throw new IllegalStateException("subscription.error.already-cancelled");
        }
        this.status = SubscriptionStatus.CANCELLED;
        this.cancelledAt = Timestamps.now();
        this.renewsAt = null;
    }
}
