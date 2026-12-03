package com.bitmeisters.fleetsafe.platform.fleet.interfaces.rest;

import com.bitmeisters.fleetsafe.platform.fleet.application.queryservices.FleetStatusReportQueryService;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.queries.GetFleetStatusReportQuery;
import com.bitmeisters.fleetsafe.platform.fleet.interfaces.rest.resources.FleetStatusReportResource;
import com.bitmeisters.fleetsafe.platform.fleet.interfaces.rest.transform.FleetValueObjectFromStringAssembler;
import com.bitmeisters.fleetsafe.platform.fleet.interfaces.rest.transform.ResponseEntityFromFleetStatusReportQueryResultAssembler;
import com.bitmeisters.fleetsafe.platform.iam.infrastructure.authorization.sfs.model.UserDetailsImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/fleet-status-reports", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Fleet Management", description = "Companies, fleets, vehicles, drivers and their assignments")
public class FleetStatusReportsController {

    private final FleetStatusReportQueryService fleetStatusReportQueryService;
    private final MessageSource messageSource;

    public FleetStatusReportsController(FleetStatusReportQueryService fleetStatusReportQueryService,
                                        MessageSource messageSource) {
        this.fleetStatusReportQueryService = fleetStatusReportQueryService;
        this.messageSource = messageSource;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('FLEET_SUPERVISOR', 'ADMINISTRATOR')")
    @Operation(summary = "Get the status report of the fleet",
            description = "Roles: FLEET_SUPERVISOR, ADMINISTRATOR. Send fleetId to report only the vehicles of that fleet.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status report",
                    content = @Content(schema = @Schema(implementation = FleetStatusReportResource.class))),
            @ApiResponse(responseCode = "404", description = "The company has no fleet with that identifier")})
    public ResponseEntity<?> getFleetStatusReport(
            @AuthenticationPrincipal UserDetailsImpl principal,
            @Parameter(description = "Only the vehicles of this fleet")
            @RequestParam(required = false) UUID fleetId) {
        var query = new GetFleetStatusReportQuery(
                FleetValueObjectFromStringAssembler.toCompanyIdFromUuid(principal.getCompanyId()),
                fleetId == null ? null : FleetValueObjectFromStringAssembler.toFleetIdFromUuid(fleetId));
        return ResponseEntityFromFleetStatusReportQueryResultAssembler.toResponseEntityFromOptional(
                fleetStatusReportQueryService.handle(query), messageSource);
    }
}