package com.bitmeisters.fleetsafe.platform.subscriptions.infrastructure.persistence.jpa.adapters;

import com.bitmeisters.fleetsafe.platform.shared.infrastructure.events.DomainEventPublisher;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.SubscriptionStatus;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.repositories.SubscriptionRepository;
import com.bitmeisters.fleetsafe.platform.subscriptions.infrastructure.persistence.jpa.assemblers.SubscriptionPersistenceAssembler;
import com.bitmeisters.fleetsafe.platform.subscriptions.infrastructure.persistence.jpa.repositories.SubscriptionPersistenceRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class SubscriptionRepositoryImpl implements SubscriptionRepository {

    private final SubscriptionPersistenceRepository subscriptionPersistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public SubscriptionRepositoryImpl(SubscriptionPersistenceRepository subscriptionPersistenceRepository,
                                      DomainEventPublisher domainEventPublisher) {
        this.subscriptionPersistenceRepository = subscriptionPersistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public Optional<Subscription> findById(UUID id) {
        return subscriptionPersistenceRepository.findById(id)
                .map(SubscriptionPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public Optional<Subscription> findActiveByCompanyId(CompanyId companyId) {
        return subscriptionPersistenceRepository
                .findFirstByCompanyIdAndStatusOrderByStartedAtDesc(companyId.value(), SubscriptionStatus.ACTIVE)
                .map(SubscriptionPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public boolean existsByPaymentId(String paymentId) {
        return subscriptionPersistenceRepository.existsByPaymentId(paymentId);
    }

    @Override
    public Subscription save(Subscription subscription) {
        var saved = subscriptionPersistenceRepository.save(
                SubscriptionPersistenceAssembler.toPersistenceFromDomain(subscription));
        domainEventPublisher.publishAndClearEvents(subscription);
        return SubscriptionPersistenceAssembler.toDomainFromPersistence(saved);
    }
}
