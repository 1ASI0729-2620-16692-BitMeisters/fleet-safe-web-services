package com.bitmeisters.fleetsafe.platform.evaluation.application.internal.queryservices;

import com.bitmeisters.fleetsafe.platform.evaluation.application.queryservices.VehicleStatusHistoryQueryService;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.Evaluation;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.OperationalAuthorization;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries.GetVehicleStatusHistoryQuery;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.AuthorizationStatus;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.StatusChangeOrigin;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleStatusChange;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.repositories.EvaluationRepository;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.repositories.OperationalAuthorizationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Builds the status history of a vehicle from its operational authorizations. Each authorization is a
 * change: lifting a block when it overrides another one, a reevaluation when its inspection had already
 * been evaluated, and the evaluation of an inspection otherwise.
 */
@Slf4j
@Service
public class VehicleStatusHistoryQueryServiceImpl implements VehicleStatusHistoryQueryService {

    private final OperationalAuthorizationRepository operationalAuthorizationRepository;
    private final EvaluationRepository evaluationRepository;

    public VehicleStatusHistoryQueryServiceImpl(OperationalAuthorizationRepository operationalAuthorizationRepository,
                                                EvaluationRepository evaluationRepository) {
        this.operationalAuthorizationRepository = operationalAuthorizationRepository;
        this.evaluationRepository = evaluationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleStatusChange> handle(GetVehicleStatusHistoryQuery query) {
        var oldestFirst = new ArrayList<>(operationalAuthorizationRepository.findAllByVehicleIdOrderByAuthorizedAtDesc(query.vehicleId()));
        Collections.reverse(oldestFirst);
        var evaluations = evaluationRepository.findAllById(oldestFirst.stream().map(OperationalAuthorization::getEvaluationId).distinct().toList()).stream()
                .collect(Collectors.toMap(Evaluation::getId, Function.identity()));

        var evaluatedInspections = new HashSet<InspectionId>();
        var changes = new ArrayList<VehicleStatusChange>();
        AuthorizationStatus previousStatus = null;
        for (var authorization : oldestFirst) {
            var evaluation = evaluations.get(authorization.getEvaluationId());
            var inspectionId = evaluation == null ? null : evaluation.getInspectionId();
            StatusChangeOrigin origin;
            if (authorization.isOverride()) {
                origin = StatusChangeOrigin.BLOCK_LIFT;
            } else if (inspectionId != null && !evaluatedInspections.add(inspectionId)) {
                origin = StatusChangeOrigin.REEVALUATION;
            } else {
                origin = StatusChangeOrigin.INSPECTION;
            }
            changes.add(new VehicleStatusChange(authorization.getId(), inspectionId, origin, previousStatus,
                    authorization.getStatus(), authorization.getOverrideReason(), authorization.getAuthorizedBy(),
                    authorization.getAuthorizedAt()));
            previousStatus = authorization.getStatus();
        }
        Collections.reverse(changes);
        log.debug("Found {} status changes for vehicleId: {}", changes.size(), query.vehicleId().value());
        return changes;
    }
}
