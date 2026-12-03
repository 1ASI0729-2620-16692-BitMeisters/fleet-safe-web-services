package com.bitmeisters.fleetsafe.platform.subscriptions.domain.repositories;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;

import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository {

    Optional<Subscription> findById(UUID id);

    Optional<Subscription> findActiveByCompanyId(CompanyId companyId);

    boolean existsByPaymentId(String paymentId);

    Subscription save(Subscription subscription);
}
