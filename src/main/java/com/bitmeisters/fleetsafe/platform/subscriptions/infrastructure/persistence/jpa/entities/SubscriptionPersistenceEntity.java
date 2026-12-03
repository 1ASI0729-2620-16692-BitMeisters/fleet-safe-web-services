package com.bitmeisters.fleetsafe.platform.subscriptions.infrastructure.persistence.jpa.entities;

import com.bitmeisters.fleetsafe.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.SubscriptionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "subscriptions", indexes = @Index(name = "ix_subscriptions_company_id_status", columnList = "company_id, status"))
@Getter
@Setter
@NoArgsConstructor
public class SubscriptionPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "company_id", nullable = false)
    private UUID companyId;

    @Column(name = "plan_code", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private PlanCode planCode;

    @Column(name = "vehicles", nullable = false)
    private int vehicles;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "renews_at")
    private Instant renewsAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "subscribed_by", nullable = false)
    private UUID subscribedBy;

    @Column(name = "payment_id")
    private String paymentId;
}
