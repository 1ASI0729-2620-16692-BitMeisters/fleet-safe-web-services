package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.aggregates.Subscription;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.Plan;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

public class ResponseEntityFromSubscriptionQueryResultAssembler {

    public static ResponseEntity<?> toResponseEntityFromPlans(List<Plan> plans) {
        return ResponseEntity.ok(plans.stream()
                .map(PlanResourceFromValueObjectAssembler::toResourceFromValueObject)
                .toList());
    }

    public static ResponseEntity<?> toResponseEntityFromOptional(Optional<Subscription> subscription,
                                                                 MessageSource messageSource) {
        return subscription
                .<ResponseEntity<?>>map(found -> ResponseEntity.ok(
                        SubscriptionResourceFromEntityAssembler.toResourceFromEntity(found)))
                .orElseGet(() -> {
                    var detail = messageSource.getMessage("subscription.error.no-active-subscription", null,
                            "subscription.error.no-active-subscription", LocaleContextHolder.getLocale());
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detail));
                });
    }
}
