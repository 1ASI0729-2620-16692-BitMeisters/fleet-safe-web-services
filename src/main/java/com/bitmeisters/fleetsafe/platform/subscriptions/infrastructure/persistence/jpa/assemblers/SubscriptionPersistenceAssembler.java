package com.bitmeisters.fleetsafe.platform.subscriptions.infrastructure.persistence.jpa.assemblers;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.infrastructure.persistence.jpa.entities.SubscriptionPersistenceEntity;

public final class SubscriptionPersistenceAssembler {

    private SubscriptionPersistenceAssembler() {
    }

    public static Subscription toDomainFromPersistence(SubscriptionPersistenceEntity entity) {
        if (entity == null) return null;
        return Subscription.restore(
                entity.getId(),
                new CompanyId(entity.getCompanyId()),
                entity.getPlanCode(),
                entity.getVehicles(),
                entity.getStatus(),
                entity.getStartedAt(),
                entity.getRenewsAt(),
                entity.getCancelledAt(),
                entity.getSubscribedBy(),
                entity.getPaymentId(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    public static SubscriptionPersistenceEntity toPersistenceFromDomain(Subscription subscription) {
        if (subscription == null) return null;
        var entity = new SubscriptionPersistenceEntity();
        if (subscription.getId() != null) {
            entity.setId(subscription.getId());
            entity.setCreatedAt(subscription.getCreatedAt());
        }
        entity.setCompanyId(subscription.getCompanyId().value());
        entity.setPlanCode(subscription.getPlanCode());
        entity.setVehicles(subscription.getVehicles());
        entity.setStatus(subscription.getStatus());
        entity.setStartedAt(subscription.getStartedAt());
        entity.setRenewsAt(subscription.getRenewsAt());
        entity.setCancelledAt(subscription.getCancelledAt());
        entity.setSubscribedBy(subscription.getSubscribedBy());
        entity.setPaymentId(subscription.getPaymentId());
        return entity;
    }
}
