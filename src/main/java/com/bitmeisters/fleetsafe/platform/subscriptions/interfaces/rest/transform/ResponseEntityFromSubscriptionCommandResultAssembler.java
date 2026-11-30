package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.shared.application.patterns.Result;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices.SubscriptionCommandFailure;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

public class ResponseEntityFromSubscriptionCommandResultAssembler {

    private static HttpStatus statusFromFailure(SubscriptionCommandFailure failure) {
        return switch (failure) {
            case SubscriptionCommandFailure.PlanRequiresSalesContact planRequiresSalesContact -> HttpStatus.UNPROCESSABLE_CONTENT;
            case SubscriptionCommandFailure.VehicleLimitExceeded vehicleLimitExceeded -> HttpStatus.UNPROCESSABLE_CONTENT;
            case SubscriptionCommandFailure.AlreadySubscribed alreadySubscribed -> HttpStatus.CONFLICT;
            case SubscriptionCommandFailure.NotFound notFound -> HttpStatus.NOT_FOUND;
            case SubscriptionCommandFailure.AlreadyCancelled alreadyCancelled -> HttpStatus.CONFLICT;
        };
    }

    private static String localizedMessage(MessageSource messageSource, String messageKey) {
        return messageSource.getMessage(messageKey, null, messageKey, LocaleContextHolder.getLocale());
    }

    public static ResponseEntity<?> toResponseEntityFromResult(
            Result<Subscription, SubscriptionCommandFailure> result,
            MessageSource messageSource,
            HttpStatus successStatus) {
        return result.fold(
                subscription -> new ResponseEntity<>(
                        SubscriptionResourceFromEntityAssembler.toResourceFromEntity(subscription),
                        successStatus),
                failure -> {
                    var status = statusFromFailure(failure);
                    return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(
                            status,
                            localizedMessage(messageSource, failure.messageKey())));
                });
    }
}
