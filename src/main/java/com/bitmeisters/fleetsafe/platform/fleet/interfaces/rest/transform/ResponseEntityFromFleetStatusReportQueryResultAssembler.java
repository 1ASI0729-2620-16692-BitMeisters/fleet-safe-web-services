package com.bitmeisters.fleetsafe.platform.fleet.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.fleet.application.queryservices.FleetStatusReport;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import java.util.Optional;

public class ResponseEntityFromFleetStatusReportQueryResultAssembler {

    public static ResponseEntity<?> toResponseEntityFromOptional(Optional<FleetStatusReport> report,
                                                                 MessageSource messageSource) {
        return report.<ResponseEntity<?>>map(found -> ResponseEntity.ok(
                        FleetStatusReportResourceFromEntityAssembler.toResourceFromEntity(found)))
                .orElseGet(() -> {
                    var messageKey = "fleet.report.error.fleet-not-found";
                    var message = messageSource.getMessage(messageKey, null, messageKey, LocaleContextHolder.getLocale());
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, message));
                });
    }
}