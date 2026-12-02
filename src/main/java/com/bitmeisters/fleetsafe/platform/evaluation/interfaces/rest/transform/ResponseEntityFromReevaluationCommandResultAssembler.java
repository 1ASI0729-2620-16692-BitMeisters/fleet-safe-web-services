package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices.ReevaluationCommandFailure;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.OperationalAuthorization;
import com.bitmeisters.fleetsafe.platform.shared.application.patterns.Result;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

public class ResponseEntityFromReevaluationCommandResultAssembler {

    private static HttpStatus statusFromFailure(ReevaluationCommandFailure failure) {
        return switch (failure) {
            case ReevaluationCommandFailure.AuthorizationNotFound notFound -> HttpStatus.NOT_FOUND;
            case ReevaluationCommandFailure.IncidentNotFound notFound -> HttpStatus.NOT_FOUND;
            case ReevaluationCommandFailure.InspectionNotFound notFound -> HttpStatus.NOT_FOUND;
            case ReevaluationCommandFailure.NotBlocked notBlocked -> HttpStatus.CONFLICT;
            case ReevaluationCommandFailure.IncidentNotOfVehicle wrongVehicle -> HttpStatus.CONFLICT;
            case ReevaluationCommandFailure.IncidentStillOpen stillOpen -> HttpStatus.CONFLICT;
            case ReevaluationCommandFailure.NothingToEvaluate nothingToEvaluate -> HttpStatus.UNPROCESSABLE_CONTENT;
            case ReevaluationCommandFailure.CorrectionPending correctionPending -> HttpStatus.CONFLICT;
        };
    }

    public static ResponseEntity<?> toResponseEntityFromResult(
            Result<OperationalAuthorization, ReevaluationCommandFailure> result,
            MessageSource messageSource) {

        return result.fold(
                authorization -> new ResponseEntity<>(
                        OperationalAuthorizationResourceFromEntityAssembler
                                .toResourceFromEntity(authorization),
                        HttpStatus.CREATED),
                failure -> {
                    var status = statusFromFailure(failure);
                    var message = messageSource.getMessage(
                            failure.messageKey(),
                            null,
                            failure.messageKey(),
                            LocaleContextHolder.getLocale());

                    return ResponseEntity.status(status)
                            .body(ProblemDetail.forStatusAndDetail(status, message));
                });
    }
}