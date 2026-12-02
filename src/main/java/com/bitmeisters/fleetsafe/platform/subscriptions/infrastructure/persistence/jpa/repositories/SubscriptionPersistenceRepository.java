package com.bitmeisters.fleetsafe.platform.subscriptions.infrastructure.persistence.jpa.repositories;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.SubscriptionStatus;
import com.bitmeisters.fleetsafe.platform.subscriptions.infrastructure.persistence.jpa.entities.SubscriptionPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubscriptionPersistenceRepository extends JpaRepository<SubscriptionPersistenceEntity, UUID> {

    Optional<SubscriptionPersistenceEntity> findFirstByCompanyIdAndStatusOrderByStartedAtDesc(UUID companyId,
                                                                                               SubscriptionStatus status);

    boolean existsByPaymentId(String paymentId);
}
