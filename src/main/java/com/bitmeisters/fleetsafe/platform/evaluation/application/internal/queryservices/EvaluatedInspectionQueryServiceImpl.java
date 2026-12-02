package com.bitmeisters.fleetsafe.platform.evaluation.application.internal.queryservices;

import com.bitmeisters.fleetsafe.platform.evaluation.application.queryservices.EvaluatedInspectionQueryService;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.Evaluation;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.OperationalAuthorization;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries.GetEvaluatedInspectionsByVehicleIdQuery;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.EvaluatedInspection;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.repositories.EvaluationRepository;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.repositories.OperationalAuthorizationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class EvaluatedInspectionQueryServiceImpl implements EvaluatedInspectionQueryService {

    private final OperationalAuthorizationRepository operationalAuthorizationRepository;
    private final EvaluationRepository evaluationRepository;

    public EvaluatedInspectionQueryServiceImpl(OperationalAuthorizationRepository operationalAuthorizationRepository,
                                               EvaluationRepository evaluationRepository) {
        this.operationalAuthorizationRepository = operationalAuthorizationRepository;
        this.evaluationRepository = evaluationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluatedInspection> handle(GetEvaluatedInspectionsByVehicleIdQuery query) {
        var authorizations = operationalAuthorizationRepository.findAllByVehicleIdOrderByAuthorizedAtDesc(query.vehicleId()).stream()
                .filter(authorization -> !authorization.isOverride())
                .toList();
        var evaluations = evaluationRepository.findAllById(authorizations.stream().map(OperationalAuthorization::getEvaluationId).toList()).stream()
                .collect(Collectors.toMap(Evaluation::getId, Function.identity()));
        var results = authorizations.stream()
                .filter(authorization -> evaluations.containsKey(authorization.getEvaluationId()))
                .map(authorization -> {
                    var evaluation = evaluations.get(authorization.getEvaluationId());
                    return new EvaluatedInspection(evaluation.getId(), evaluation.getInspectionId(), authorization.getStatus(), evaluation.getEvaluatedAt());
                })
                .toList();
        log.debug("Found {} evaluated inspections for vehicleId: {}", results.size(), query.vehicleId().value());
        return results;
    }
}
