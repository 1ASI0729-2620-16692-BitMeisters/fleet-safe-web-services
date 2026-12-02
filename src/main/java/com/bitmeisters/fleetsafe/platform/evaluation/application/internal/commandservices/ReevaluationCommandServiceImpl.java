package com.bitmeisters.fleetsafe.platform.evaluation.application.internal.commandservices;

import com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices.ReevaluationCommandFailure;
import com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices.ReevaluationCommandService;
import com.bitmeisters.fleetsafe.platform.evaluation.application.internal.outboundservices.acl.ExternalIncidentsService;
import com.bitmeisters.fleetsafe.platform.evaluation.application.internal.outboundservices.acl.ExternalInspectionService;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.Evaluation;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.OperationalAuthorization;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.commands.ReevaluateVehicleCommand;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.repositories.EvaluationRepository;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.repositories.EvaluationRuleRepository;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.repositories.OperationalAuthorizationRepository;
import com.bitmeisters.fleetsafe.platform.shared.application.patterns.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ReevaluationCommandServiceImpl implements ReevaluationCommandService {

    private final EvaluationRepository evaluationRepository;
    private final EvaluationRuleRepository evaluationRuleRepository;
    private final OperationalAuthorizationRepository operationalAuthorizationRepository;
    private final ExternalInspectionService externalInspectionService;
    private final ExternalIncidentsService externalIncidentsService;

    public ReevaluationCommandServiceImpl(EvaluationRepository evaluationRepository,
                                          EvaluationRuleRepository evaluationRuleRepository,
                                          OperationalAuthorizationRepository operationalAuthorizationRepository,
                                          ExternalInspectionService externalInspectionService,
                                          ExternalIncidentsService externalIncidentsService) {
        this.evaluationRepository = evaluationRepository;
        this.evaluationRuleRepository = evaluationRuleRepository;
        this.operationalAuthorizationRepository = operationalAuthorizationRepository;
        this.externalInspectionService = externalInspectionService;
        this.externalIncidentsService = externalIncidentsService;
    }

    @Override
    @Transactional
    public Result<OperationalAuthorization, ReevaluationCommandFailure> handle(ReevaluateVehicleCommand command) {
        var current = operationalAuthorizationRepository.findFirstByVehicleIdOrderByAuthorizedAtDesc(command.vehicleId());
        if (current.isEmpty()) {
            log.warn("No authorization to reevaluate for vehicleId={}", command.vehicleId().value());
            return Result.failure(new ReevaluationCommandFailure.AuthorizationNotFound());
        }
        if (!current.get().isBlocked()) {
            log.warn("Vehicle is not blocked: vehicleId={}, status={}", command.vehicleId().value(), current.get().getStatus());
            return Result.failure(new ReevaluationCommandFailure.NotBlocked());
        }
        var correction = externalIncidentsService.correctionOf(command.incidentId());
        if (correction.isEmpty()) {
            log.warn("Incident not found for reevaluation: incidentId={}", command.incidentId().value());
            return Result.failure(new ReevaluationCommandFailure.IncidentNotFound());
        }
        if (!correction.get().belongsTo(command.vehicleId())) {
            log.warn("Incident does not belong to the vehicle: incidentId={}, vehicleId={}",
                    command.incidentId().value(), command.vehicleId().value());
            return Result.failure(new ReevaluationCommandFailure.IncidentNotOfVehicle());
        }
        if (correction.get().incidentOpen()) {
            log.warn("Incident still open: incidentId={}", command.incidentId().value());
            return Result.failure(new ReevaluationCommandFailure.IncidentStillOpen());
        }

        if (!correction.get().completed()) {
            log.warn("Incident correction is pending: incidentId={}", command.incidentId().value());
            return Result.failure(new ReevaluationCommandFailure.CorrectionPending());
        }
        var previous = evaluationRepository.findById(current.get().getEvaluationId());
        if (previous.isEmpty()) {
            log.warn("Previous evaluation not found: evaluationId={}", current.get().getEvaluationId());
            return Result.failure(new ReevaluationCommandFailure.InspectionNotFound());
        }
        var inspection = externalInspectionService.evaluationOf(previous.get().getInspectionId().value(), command.requestedBy());
        if (inspection.isEmpty()) {
            log.warn("Inspection not found for reevaluation: inspectionId={}", previous.get().getInspectionId().value());
            return Result.failure(new ReevaluationCommandFailure.InspectionNotFound());
        }
        if (inspection.get().results().isEmpty()) {
            log.warn("Inspection without results: inspectionId={}", previous.get().getInspectionId().value());
            return Result.failure(new ReevaluationCommandFailure.NothingToEvaluate());
        }
        var evaluation = evaluationRepository.save(new Evaluation(inspection.get(), evaluationRuleRepository.findAllByActiveTrue()));
        var authorization = operationalAuthorizationRepository.save(
                new OperationalAuthorization(evaluation, command.vehicleId()));
        log.info("Vehicle reevaluated: vehicleId={}, incidentId={}, requestedBy={}, status={}",
                command.vehicleId().value(), command.incidentId().value(), command.requestedBy(), authorization.getStatus());
        return Result.success(authorization);
    }
}