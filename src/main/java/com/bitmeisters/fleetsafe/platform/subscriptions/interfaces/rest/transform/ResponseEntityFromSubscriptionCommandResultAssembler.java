package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.shared.application.patterns.Result;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices.SubscriptionCommandFailure;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Payment;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.function.Function;

public class ResponseEntityFromSubscriptionCommandResultAssembler {

    private static HttpStatus statusFromFailure(SubscriptionCommandFailure failure) {
        return switch (failure) {
            case SubscriptionCommandFailure.PlanRequiresSalesContact planRequiresSalesContact -> HttpStatus.UNPROCESSABLE_CONTENT;
            case SubscriptionCommandFailure.VehicleLimitExceeded vehicleLimitExceeded -> HttpStatus.UNPROCESSABLE_CONTENT;
            case SubscriptionCommandFailure.AlreadySubscribed alreadySubscribed -> HttpStatus.CONFLICT;
            case SubscriptionCommandFailure.NotFound notFound -> HttpStatus.NOT_FOUND;
            case SubscriptionCommandFailure.AlreadyCancelled alreadyCancelled -> HttpStatus.CONFLICT;
            case SubscriptionCommandFailure.PaymentNotRequired paymentNotRequired -> HttpStatus.UNPROCESSABLE_CONTENT;
            case SubscriptionCommandFailure.PaymentServiceUnavailable paymentServiceUnavailable -> HttpStatus.SERVICE_UNAVAILABLE;
            case SubscriptionCommandFailure.PaymentRequired paymentRequired -> HttpStatus.UNPROCESSABLE_CONTENT;
            case SubscriptionCommandFailure.PaymentNotConfirmed paymentNotConfirmed -> HttpStatus.UNPROCESSABLE_CONTENT;
            case SubscriptionCommandFailure.PaymentAlreadyUsed paymentAlreadyUsed -> HttpStatus.CONFLICT;
        };
    }

    private static String localizedMessage(MessageSource messageSource, String messageKey) {
        return messageSource.getMessage(messageKey, null, messageKey, LocaleContextHolder.getLocale());
    }

    private static <T> ResponseEntity<?> toResponseEntity(Result<T, SubscriptionCommandFailure> result,
                                                          Function<T, ?> toResource,
                                                          MessageSource messageSource,
                                                          HttpStatus successStatus) {
        return result.fold(
                value -> new ResponseEntity<>(toResource.apply(value), successStatus),
                failure -> {
                    var status = statusFromFailure(failure);
                    return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(
                            status,
                            localizedMessage(messageSource, failure.messageKey())));
                });
    }

    public static ResponseEntity<?> toResponseEntityFromResult(
            Result<Subscription, SubscriptionCommandFailure> result,
            MessageSource messageSource,
            HttpStatus successStatus) {
        return toResponseEntity(result, SubscriptionResourceFromEntityAssembler::toResourceFromEntity,
                messageSource, successStatus);
    }

    public static ResponseEntity<?> toResponseEntityFromPaymentResult(
            Result<Payment, SubscriptionCommandFailure> result,
            MessageSource messageSource) {
        return toResponseEntity(result, SubscriptionPaymentResourceFromValueObjectAssembler::toResourceFromValueObject,
                messageSource, HttpStatus.CREATED);
    }
}
