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
        var plan = PlanCatalog.of(command.planCode());
        if (!plan.selfService()) {
            log.warn("Plan requires contacting sales: companyId={}, plan={}", command.companyId().value(), command.planCode());
            return Result.failure(new SubscriptionCommandFailure.PlanRequiresSalesContact());
        }
        if (!plan.covers(command.vehicles())) {
            log.warn("Vehicle limit exceeded: companyId={}, plan={}, vehicles={}",
                    command.companyId().value(), command.planCode(), command.vehicles());
            return Result.failure(new SubscriptionCommandFailure.VehicleLimitExceeded());
        }
        var current = subscriptionRepository.findActiveByCompanyId(command.companyId());
        if (current.isPresent() && current.get().matches(command.planCode(), command.vehicles())) {
            log.warn("Company already subscribed: companyId={}, plan={}, vehicles={}",
                    command.companyId().value(), command.planCode(), command.vehicles());
            return Result.failure(new SubscriptionCommandFailure.AlreadySubscribed());
        }
        current.ifPresent(previous -> {
            previous.cancel();
            subscriptionRepository.save(previous);
            log.info("Subscription replaced: id={}, plan={}", previous.getId(), previous.getPlanCode());
        });
        var subscription = subscriptionRepository.save(new Subscription(command));
        log.info("Company subscribed: id={}, companyId={}, plan={}, vehicles={}",
                subscription.getId(), command.companyId().value(), command.planCode(), command.vehicles());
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
