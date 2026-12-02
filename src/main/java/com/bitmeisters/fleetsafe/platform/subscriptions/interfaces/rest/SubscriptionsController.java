package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest;

import com.bitmeisters.fleetsafe.platform.iam.infrastructure.authorization.sfs.model.UserDetailsImpl;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.queryservices.SubscriptionQueryService;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.queries.GetCurrentSubscriptionByCompanyIdQuery;
import com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources.SubscribeResource;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources.SubscriptionResource;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources.UpdateSubscriptionResource;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform.ResponseEntityFromSubscriptionCommandResultAssembler;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform.ResponseEntityFromSubscriptionQueryResultAssembler;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform.SubscribeCompanyCommandFromResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/subscriptions", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Subscriptions", description = "Plans of FleetSafe and the subscription of each company")
public class SubscriptionsController {

    private final SubscriptionCommandService subscriptionCommandService;
    private final SubscriptionQueryService subscriptionQueryService;
    private final MessageSource messageSource;

    public SubscriptionsController(SubscriptionCommandService subscriptionCommandService,
                                   SubscriptionQueryService subscriptionQueryService,
                                   MessageSource messageSource) {
        this.subscriptionCommandService = subscriptionCommandService;
        this.subscriptionQueryService = subscriptionQueryService;
        this.messageSource = messageSource;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    @Operation(summary = "Subscribe the company to a plan",
            description = "Roles: ADMINISTRATOR. The company is the one of the token. Subscribing to another plan or "
                    + "number of vehicles cancels the current subscription. More vehicles than the plan covers, or "
                    + "ENTERPRISE, which is agreed with sales, answer 422.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Company subscribed",
                    content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "403", description = "The role does not allow this operation"),
            @ApiResponse(responseCode = "409", description = "The company already has that plan for that number of vehicles"),
            @ApiResponse(responseCode = "422", description = "The plan does not cover that many vehicles, or it is agreed with sales")})
    public ResponseEntity<?> subscribe(@AuthenticationPrincipal UserDetailsImpl principal,
                                       @Valid @RequestBody SubscribeResource resource) {
        var command = SubscribeCompanyCommandFromResourceAssembler.toCommandFromResource(
                principal.getCompanyId(), principal.getId(), resource);
        return ResponseEntityFromSubscriptionCommandResultAssembler.toResponseEntityFromResult(
                subscriptionCommandService.handle(command), messageSource, HttpStatus.CREATED);
    }

    @GetMapping("/current")
    @Operation(summary = "Get the current subscription of the company",
            description = "Roles: any authenticated user of the company. Answers 404 while the company has no active subscription.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "The active subscription",
                    content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "404", description = "The company has no active subscription")})
    public ResponseEntity<?> getCurrentSubscription(@AuthenticationPrincipal UserDetailsImpl principal) {
        var query = new GetCurrentSubscriptionByCompanyIdQuery(new CompanyId(principal.getCompanyId()));
        return ResponseEntityFromSubscriptionQueryResultAssembler.toResponseEntityFromOptional(
                subscriptionQueryService.handle(query), messageSource);
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    @Operation(summary = "Cancel a subscription of the company",
            description = "Roles: ADMINISTRATOR. Send status CANCELLED; the subscription no longer renews.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subscription cancelled",
                    content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "403", description = "The role does not allow this operation"),
            @ApiResponse(responseCode = "404", description = "The company has no subscription with that identifier"),
            @ApiResponse(responseCode = "409", description = "The subscription is already cancelled")})
    public ResponseEntity<?> cancelSubscription(@AuthenticationPrincipal UserDetailsImpl principal,
                                                @PathVariable UUID id,
                                                @Valid @RequestBody UpdateSubscriptionResource resource) {
        var command = new CancelSubscriptionCommand(id, new CompanyId(principal.getCompanyId()));
        return ResponseEntityFromSubscriptionCommandResultAssembler.toResponseEntityFromResult(
                subscriptionCommandService.handle(command), messageSource, HttpStatus.OK);
    }
}
