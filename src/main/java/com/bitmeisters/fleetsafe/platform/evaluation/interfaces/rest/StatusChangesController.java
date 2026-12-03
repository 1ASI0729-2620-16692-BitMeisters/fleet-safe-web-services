package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest;

import com.bitmeisters.fleetsafe.platform.evaluation.application.queryservices.VehicleStatusHistoryQueryService;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries.GetVehicleStatusHistoryQuery;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.resources.VehicleStatusChangeResource;
import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.transform.VehicleStatusChangeResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/status-changes", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Status Changes", description = "History of the operational status of each vehicle")
public class StatusChangesController {

    private final VehicleStatusHistoryQueryService vehicleStatusHistoryQueryService;

    public StatusChangesController(VehicleStatusHistoryQueryService vehicleStatusHistoryQueryService) {
        this.vehicleStatusHistoryQueryService = vehicleStatusHistoryQueryService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('FLEET_SUPERVISOR', 'ADMINISTRATOR')")
    @Operation(summary = "List the status history of a vehicle",
            description = "Roles: FLEET_SUPERVISOR, ADMINISTRATOR. Each change of the operational status of the vehicle, most recent first, with the status before and after it and what caused it: an inspection, a reevaluation or the lifting of a block.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status history of the vehicle",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = VehicleStatusChangeResource.class)))),
            @ApiResponse(responseCode = "403", description = "The role does not allow this operation")})
    public ResponseEntity<?> getStatusChanges(@RequestParam UUID vehicleId) {
        return ResponseEntity.ok(vehicleStatusHistoryQueryService
                .handle(new GetVehicleStatusHistoryQuery(new VehicleId(vehicleId))).stream()
                .map(VehicleStatusChangeResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }
}
