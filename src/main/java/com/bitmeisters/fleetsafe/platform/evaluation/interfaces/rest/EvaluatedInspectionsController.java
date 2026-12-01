package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest;

import com.bitmeisters.fleetsafe.platform.evaluation.application.queryservices.EvaluatedInspectionQueryService;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries.GetEvaluatedInspectionsByVehicleIdQuery;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.resources.EvaluatedInspectionResource;
import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.transform.EvaluatedInspectionResourceFromEntityAssembler;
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
@RequestMapping(value = "/api/v1/evaluations", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Evaluations", description = "Evaluation of completed inspections against the rules of the company")
public class EvaluatedInspectionsController {

    private final EvaluatedInspectionQueryService evaluatedInspectionQueryService;

    public EvaluatedInspectionsController(EvaluatedInspectionQueryService evaluatedInspectionQueryService) {
        this.evaluatedInspectionQueryService = evaluatedInspectionQueryService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('FLEET_SUPERVISOR', 'ADMINISTRATOR')")
    @Operation(summary = "List the evaluations of the inspections of a vehicle",
            description = "Roles: FLEET_SUPERVISOR, ADMINISTRATOR. The status that each evaluation gave to the vehicle, most recent first. Inspections that were not evaluated do not appear.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Evaluations of the vehicle",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EvaluatedInspectionResource.class)))),
            @ApiResponse(responseCode = "403", description = "The role does not allow this operation")})
    public ResponseEntity<?> getEvaluatedInspections(@RequestParam UUID vehicleId) {
        return ResponseEntity.ok(evaluatedInspectionQueryService
                .handle(new GetEvaluatedInspectionsByVehicleIdQuery(new VehicleId(vehicleId))).stream()
                .map(EvaluatedInspectionResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }
}
