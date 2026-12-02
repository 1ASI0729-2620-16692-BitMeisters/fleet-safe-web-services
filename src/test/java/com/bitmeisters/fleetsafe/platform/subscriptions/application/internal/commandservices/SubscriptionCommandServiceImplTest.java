package com.bitmeisters.fleetsafe.platform.subscriptions.application.internal.commandservices;

import com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices.SubscriptionCommandFailure;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.internal.outboundservices.payments.PaymentService;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.SubscribeCompanyCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Payment;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PaymentOrder;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCatalog;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.PlanCode;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.SubscriptionStatus;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.repositories.SubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionCommandServiceImplTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private SubscriptionCommandServiceImpl subscriptionCommandService;

    private final CompanyId company = new CompanyId(UUID.randomUUID());
    private static final String PAYMENT = "pi_test";

    private final UUID administrator = UUID.randomUUID();

    private SubscribeCompanyCommand subscribeTo(PlanCode plan) {
        return subscribeTo(plan, 5);
    }

    private SubscribeCompanyCommand subscribeTo(PlanCode plan, int vehicles) {
        return new SubscribeCompanyCommand(company, plan, vehicles, administrator, plan == PlanCode.FREE ? null : PAYMENT);
    }

    private void confirmPayment(PlanCode plan, int vehicles) {
        var order = PaymentOrder.of(company, PlanCatalog.of(plan), vehicles);
        when(paymentService.findById(PAYMENT)).thenReturn(Optional.of(new Payment(PAYMENT, null, order, true)));
    }

    @Test
    void rejectsMoreVehiclesThanThePlanCovers() {
        var result = subscriptionCommandService.handle(subscribeTo(PlanCode.FREE, 6));

        assertThat(result.failure()).get().isInstanceOf(SubscriptionCommandFailure.VehicleLimitExceeded.class);
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void replacesTheCurrentSubscriptionWhenTheCompanyChangesItsVehicles() {
        var current = new Subscription(subscribeTo(PlanCode.PREMIUM, 15));
        confirmPayment(PlanCode.PREMIUM, 30);
        when(subscriptionRepository.findActiveByCompanyId(company)).thenReturn(Optional.of(current));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = subscriptionCommandService.handle(subscribeTo(PlanCode.PREMIUM, 30));

        assertThat(result.success()).get().extracting(Subscription::getVehicles).isEqualTo(30);
        assertThat(current.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
    }

    @Test
    void subscribesACompanyWithoutASubscription() {
        confirmPayment(PlanCode.PREMIUM, 5);
        when(subscriptionRepository.findActiveByCompanyId(company)).thenReturn(Optional.empty());
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = subscriptionCommandService.handle(subscribeTo(PlanCode.PREMIUM));

        assertThat(result.success()).get().extracting(Subscription::getPlanCode).isEqualTo(PlanCode.PREMIUM);
    }

    @Test
    void replacesTheCurrentPlanWhenTheCompanyChangesIt() {
        var current = new Subscription(subscribeTo(PlanCode.FREE));
        confirmPayment(PlanCode.PREMIUM, 5);
        when(subscriptionRepository.findActiveByCompanyId(company)).thenReturn(Optional.of(current));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = subscriptionCommandService.handle(subscribeTo(PlanCode.PREMIUM));

        assertThat(result.success()).get().extracting(Subscription::getPlanCode).isEqualTo(PlanCode.PREMIUM);
        assertThat(current.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
        verify(subscriptionRepository, times(2)).save(any(Subscription.class));
    }

    @Test
    void rejectsSubscribingAgainToTheSamePlan() {
        when(subscriptionRepository.findActiveByCompanyId(company))
                .thenReturn(Optional.of(new Subscription(subscribeTo(PlanCode.PREMIUM))));

        var result = subscriptionCommandService.handle(subscribeTo(PlanCode.PREMIUM));

        assertThat(result.failure()).get().isInstanceOf(SubscriptionCommandFailure.AlreadySubscribed.class);
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void sendsTheEnterprisePlanToSales() {
        var result = subscriptionCommandService.handle(subscribeTo(PlanCode.ENTERPRISE));

        assertThat(result.failure()).get().isInstanceOf(SubscriptionCommandFailure.PlanRequiresSalesContact.class);
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void cancelsAnActiveSubscriptionOfTheCompany() {
        var id = UUID.randomUUID();
        when(subscriptionRepository.findById(id)).thenReturn(Optional.of(new Subscription(subscribeTo(PlanCode.PREMIUM))));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = subscriptionCommandService.handle(new CancelSubscriptionCommand(id, company));

        assertThat(result.success()).get().extracting(Subscription::getStatus).isEqualTo(SubscriptionStatus.CANCELLED);
    }

    @Test
    void doesNotCancelTheSubscriptionOfAnotherCompany() {
        var id = UUID.randomUUID();
        when(subscriptionRepository.findById(id)).thenReturn(Optional.of(new Subscription(subscribeTo(PlanCode.PREMIUM))));

        var result = subscriptionCommandService.handle(
                new CancelSubscriptionCommand(id, new CompanyId(UUID.randomUUID())));

        assertThat(result.failure()).get().isInstanceOf(SubscriptionCommandFailure.NotFound.class);
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void rejectsCancellingTwice() {
        var id = UUID.randomUUID();
        var cancelled = new Subscription(subscribeTo(PlanCode.PREMIUM));
        cancelled.cancel();
        when(subscriptionRepository.findById(id)).thenReturn(Optional.of(cancelled));

        var result = subscriptionCommandService.handle(new CancelSubscriptionCommand(id, company));

        assertThat(result.failure()).get().isInstanceOf(SubscriptionCommandFailure.AlreadyCancelled.class);
    }
}
