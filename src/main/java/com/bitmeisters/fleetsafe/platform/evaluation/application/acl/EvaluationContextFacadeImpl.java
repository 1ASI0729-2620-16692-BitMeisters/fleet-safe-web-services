package com.bitmeisters.fleetsafe.platform.evaluation.application.acl;

import com.bitmeisters.fleetsafe.platform.evaluation.application.queryservices.EvaluationQueryService;
import com.bitmeisters.fleetsafe.platform.evaluation.application.queryservices.EvaluationRuleQueryService;
import com.bitmeisters.fleetsafe.platform.evaluation.application.queryservices.OperationalAuthorizationQueryService;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.OperationalAuthorization;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries.GetCurrentAuthorizationByVehicleIdQuery;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries.GetEvaluationByIdQuery;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries.GetEvaluationRuleByIdQuery;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.RuleImpact;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.acl.EvaluationContextFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class EvaluationContextFacadeImpl implements EvaluationContextFacade {

    private final OperationalAuthorizationQueryService operationalAuthorizationQueryService;
    private final EvaluationQueryService evaluationQueryService;
    private final EvaluationRuleQueryService evaluationRuleQueryService;

    public EvaluationContextFacadeImpl(OperationalAuthorizationQueryService operationalAuthorizationQueryService,
                                       EvaluationQueryService evaluationQueryService,
                                       EvaluationRuleQueryService evaluationRuleQueryService) {
        this.operationalAuthorizationQueryService = operationalAuthorizationQueryService;
        this.evaluationQueryService = evaluationQueryService;
        this.evaluationRuleQueryService = evaluationRuleQueryService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> fetchBlockingCausesByVehicleId(UUID vehicleId) {
        return operationalAuthorizationQueryService
                .handle(new GetCurrentAuthorizationByVehicleIdQuery(new VehicleId(vehicleId)))
                .filter(OperationalAuthorization::isBlocked)
                .flatMap(authorization -> evaluationQueryService
                        .handle(new GetEvaluationByIdQuery(authorization.getEvaluationId())))
                .map(evaluation -> evaluation.getDetails().stream()
                        .filter(detail -> detail.getAppliedImpact() == RuleImpact.BLOCKING)
                        .map(detail -> evaluationRuleQueryService
                                .handle(new GetEvaluationRuleByIdQuery(detail.getEvaluationRuleId())))
                        .flatMap(Optional::stream)
                        .map(rule -> rule.getName().value())
                        .distinct()
                        .toList())
                .orElseGet(List::of);
    }
}