package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest;

import com.bitmeisters.fleetsafe.platform.subscriptions.application.queryservices.PlanQueryService;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.queries.GetPlansQuery;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources.PlanResource;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform.ResponseEntityFromSubscriptionQueryResultAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/plans", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Subscriptions", description = "Plans of FleetSafe and the subscription of each company")
public class PlansController {

    private final PlanQueryService planQueryService;

    public PlansController(PlanQueryService planQueryService) {
        this.planQueryService = planQueryService;
    }

    @GetMapping
    @Operation(summary = "List the plans", description = "Roles: any authenticated user of the company.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plans of the catalog",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlanResource.class))))})
    public ResponseEntity<?> getPlans() {
        return ResponseEntityFromSubscriptionQueryResultAssembler.toResponseEntityFromPlans(
                planQueryService.handle(new GetPlansQuery()));
    }
}
