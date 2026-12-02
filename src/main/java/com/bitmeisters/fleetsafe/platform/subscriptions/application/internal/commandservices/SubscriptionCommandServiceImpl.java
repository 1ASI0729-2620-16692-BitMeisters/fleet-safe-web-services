package com.bitmeisters.fleetsafe.platform.subscriptions.application.internal.commandservices;

import com.bitmeisters.fleetsafe.platform.shared.application.patterns.Result;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices.SubscriptionCommandFailure;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.internal.outboundservices.payments.PaymentService;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.CreateSubscriptionPaymentCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.SubscribeCompanyCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Payment;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PaymentOrder;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Plan;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCatalog;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.repositories.SubscriptionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
public class SubscriptionCommandServiceImpl implements SubscriptionCommandService {

    private final SubscriptionRepository subscriptionRepository;
    private final PaymentService paymentService;

    public SubscriptionCommandServiceImpl(SubscriptionRepository subscriptionRepository, PaymentService paymentService) {
        this.subscriptionRepository = subscriptionRepository;
        this.paymentService = paymentService;
    }

    /**
     * Checks that the company can take the plan for that number of vehicles: the plan is self-service, it
     * covers the vehicles and the company does not already have it.
     */
    private Optional<SubscriptionCommandFailure> checkPlan(CompanyId companyId, Plan plan, int vehicles) {
        if (!plan.selfService()) {
            log.warn("Plan requires contacting sales: companyId={}, plan={}", companyId.value(), plan.code());
            return Optional.of(new SubscriptionCommandFailure.PlanRequiresSalesContact());
        }
        if (!plan.covers(vehicles)) {
            log.warn("Vehicle limit exceeded: companyId={}, plan={}, vehicles={}", companyId.value(), plan.code(), vehicles);
            return Optional.of(new SubscriptionCommandFailure.VehicleLimitExceeded());
        }
        if (isAlreadySubscribed(companyId, plan.code(), vehicles)) {
            log.warn("Company already subscribed: companyId={}, plan={}, vehicles={}", companyId.value(), plan.code(), vehicles);
            return Optional.of(new SubscriptionCommandFailure.AlreadySubscribed());
        }
        return Optional.empty();
    }

    private boolean isAlreadySubscribed(CompanyId companyId, PlanCode planCode, int vehicles) {
        return subscriptionRepository.findActiveByCompanyId(companyId)
                .filter(current -> current.matches(planCode, vehicles))
                .isPresent();
    }

    /**
     * Checks with the payment gateway that the first month of a paid plan was paid for exactly this company,
     * plan and vehicles, and that the payment was not used before.
     */
    private Optional<SubscriptionCommandFailure> checkPayment(SubscribeCompanyCommand command, Plan plan) {
        var companyId = command.companyId().value();
        if (command.paymentId() == null) {
            log.warn("Payment required: companyId={}, plan={}", companyId, plan.code());
            return Optional.of(new SubscriptionCommandFailure.PaymentRequired());
        }
        if (subscriptionRepository.existsByPaymentId(command.paymentId())) {
            log.warn("Payment already used: companyId={}, paymentId={}", companyId, command.paymentId());
            return Optional.of(new SubscriptionCommandFailure.PaymentAlreadyUsed());
        }
        var payment = paymentService.findById(command.paymentId());
        if (payment.isEmpty() && !paymentService.isAvailable()) {
            log.warn("Payment service unavailable: companyId={}", companyId);
            return Optional.of(new SubscriptionCommandFailure.PaymentServiceUnavailable());
        }
        var expected = PaymentOrder.of(command.companyId(), plan, command.vehicles());
        if (payment.isEmpty() || !payment.get().confirms(expected)) {
            log.warn("Payment not confirmed: companyId={}, paymentId={}", companyId, command.paymentId());
            return Optional.of(new SubscriptionCommandFailure.PaymentNotConfirmed());
        }
        return Optional.empty();
    }

    @Override
    public Result<Payment, SubscriptionCommandFailure> handle(CreateSubscriptionPaymentCommand command) {
        var plan = PlanCatalog.of(command.planCode());
        var failure = checkPlan(command.companyId(), plan, command.vehicles());
        if (failure.isPresent()) return Result.failure(failure.get());
        if (plan.isFree()) {
            log.warn("Payment not required: companyId={}, plan={}", command.companyId().value(), command.planCode());
            return Result.failure(new SubscriptionCommandFailure.PaymentNotRequired());
        }
        var payment = paymentService.create(PaymentOrder.of(command.companyId(), plan, command.vehicles()));
        if (payment.isEmpty()) {
            log.warn("Payment service unavailable: companyId={}", command.companyId().value());
            return Result.failure(new SubscriptionCommandFailure.PaymentServiceUnavailable());
        }
        log.info("Payment created: id={}, companyId={}, plan={}, vehicles={}",
                payment.get().id(), command.companyId().value(), command.planCode(), command.vehicles());
        return Result.success(payment.get());
    }

    @Override
    @Transactional
    public Result<Subscription, SubscriptionCommandFailure> handle(SubscribeCompanyCommand command) {
        var plan = PlanCatalog.of(command.planCode());
        var failure = checkPlan(command.companyId(), plan, command.vehicles());
        if (failure.isEmpty() && !plan.isFree()) failure = checkPayment(command, plan);
        if (failure.isPresent()) return Result.failure(failure.get());
        subscriptionRepository.findActiveByCompanyId(command.companyId()).ifPresent(previous -> {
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
