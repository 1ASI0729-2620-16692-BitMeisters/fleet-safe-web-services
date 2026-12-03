package com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest;

import com.bitmeisters.fleetsafe.platform.iam.infrastructure.authorization.sfs.model.UserDetailsImpl;
import com.bitmeisters.fleetsafe.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources.CreateSubscriptionPaymentResource;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.resources.SubscriptionPaymentResource;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform.CreateSubscriptionPaymentCommandFromResourceAssembler;
import com.bitmeisters.fleetsafe.platform.subscriptions.interfaces.rest.transform.ResponseEntityFromSubscriptionCommandResultAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/subscription-payments", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Subscriptions", description = "Plans of FleetSafe and the subscription of each company")
public class SubscriptionPaymentsController {

    private final SubscriptionCommandService subscriptionCommandService;
    private final MessageSource messageSource;

    public SubscriptionPaymentsController(SubscriptionCommandService subscriptionCommandService,
                                          MessageSource messageSource) {
        this.subscriptionCommandService = subscriptionCommandService;
        this.messageSource = messageSource;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    @Operation(summary = "Start the payment of a paid plan",
            description = "Roles: ADMINISTRATOR. Creates a Stripe payment for one month of the plan for that number "
                    + "of vehicles. The browser confirms it with Stripe.js using the client secret, and then subscribes "
                    + "the company sending the payment identifier. FREE has no cost and ENTERPRISE is agreed with sales.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Payment started",
                    content = @Content(schema = @Schema(implementation = SubscriptionPaymentResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "403", description = "The role does not allow this operation"),
            @ApiResponse(responseCode = "409", description = "The company already has that plan for that number of vehicles"),
            @ApiResponse(responseCode = "422", description = "The plan has no cost, does not cover that many vehicles, or it is agreed with sales"),
            @ApiResponse(responseCode = "503", description = "The payment service is not available")})
    public ResponseEntity<?> createPayment(@AuthenticationPrincipal UserDetailsImpl principal,
                                           @Valid @RequestBody CreateSubscriptionPaymentResource resource) {
        var command = CreateSubscriptionPaymentCommandFromResourceAssembler.toCommandFromResource(
                principal.getCompanyId(), principal.getId(), resource);
        return ResponseEntityFromSubscriptionCommandResultAssembler.toResponseEntityFromPaymentResult(
                subscriptionCommandService.handle(command), messageSource);
    }
}
