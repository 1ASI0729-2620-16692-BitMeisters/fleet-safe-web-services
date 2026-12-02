package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest;

import com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices.ReevaluationCommandService;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.commands.ReevaluateVehicleCommand;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.IncidentId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.resources.ReevaluateVehicleResource;
import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.transform.ResponseEntityFromReevaluationCommandResultAssembler;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/reevaluations", produces = MediaType.APPLICATION_JSON_VALUE)
public class ReevaluationsController {

    private final ReevaluationCommandService reevaluationCommandService;
    private final MessageSource messageSource;

    public ReevaluationsController(
            ReevaluationCommandService reevaluationCommandService,
            MessageSource messageSource) {
        this.reevaluationCommandService = reevaluationCommandService;
        this.messageSource = messageSource;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('FLEET_SUPERVISOR', 'ADMINISTRATOR')")
    public ResponseEntity<?> reevaluateVehicle(
            @Valid @RequestBody ReevaluateVehicleResource resource,
            Authentication authentication) {

        var command = new ReevaluateVehicleCommand(
                new VehicleId(resource.vehicleId()),
                new IncidentId(resource.incidentId()),
                UUID.fromString(authentication.getName()));

        return ResponseEntityFromReevaluationCommandResultAssembler
                .toResponseEntityFromResult(
                        reevaluationCommandService.handle(command),
                        messageSource);
    }
}