package com.bitmeisters.fleetsafe.platform.subscriptions.application.internal.commandservices;

import com.bitmeisters.fleetsafe.platform.shared.application.patterns.Result;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices.SubscriptionCommandFailure;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.SubscribeCompanyCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCatalog;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.repositories.SubscriptionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class SubscriptionCommandServiceImpl implements SubscriptionCommandService {

    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionCommandServiceImpl(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    @Transactional
    public Result<Subscription, SubscriptionCommandFailure> handle(SubscribeCompanyCommand command) {
        if (!PlanCatalog.of(command.planCode()).selfService()) {
            log.warn("Plan requires contacting sales: companyId={}, plan={}", command.companyId().value(), command.planCode());
            return Result.failure(new SubscriptionCommandFailure.PlanRequiresSalesContact());
        }
        var current = subscriptionRepository.findActiveByCompanyId(command.companyId());
        if (current.isPresent() && current.get().isFor(command.planCode())) {
            log.warn("Company already subscribed: companyId={}, plan={}", command.companyId().value(), command.planCode());
            return Result.failure(new SubscriptionCommandFailure.AlreadySubscribed());
        }
        current.ifPresent(previous -> {
            previous.cancel();
            subscriptionRepository.save(previous);
            log.info("Subscription replaced: id={}, plan={}", previous.getId(), previous.getPlanCode());
        });
        var subscription = subscriptionRepository.save(new Subscription(command));
        log.info("Company subscribed: id={}, companyId={}, plan={}",
                subscription.getId(), command.companyId().value(), command.planCode());
        return Result.success(subscription);
    }

    @Override
    @Transactional
    public Result<Subscription, SubscriptionCommandFailure> handle(CancelSubscriptionCommand command) {
        var subscription = subscriptionRepository.findById(command.subscriptionId())
                .filter(found -> found.belongsTo(command.companyId()));
        if (subscription.isEmpty()) {
            log.warn("Subscription not found: id={}, companyId={}", command.subscriptionId(), command.companyId().value());
            return Result.failure(new SubscriptionCommandFailure.NotFound());
        }
        if (!subscription.get().isActive()) {
            log.warn("Subscription already cancelled: id={}", command.subscriptionId());
            return Result.failure(new SubscriptionCommandFailure.AlreadyCancelled());
        }
        subscription.get().cancel();
        var cancelled = subscriptionRepository.save(subscription.get());
        log.info("Subscription cancelled: id={}", cancelled.getId());
        return Result.success(cancelled);
    }
}
