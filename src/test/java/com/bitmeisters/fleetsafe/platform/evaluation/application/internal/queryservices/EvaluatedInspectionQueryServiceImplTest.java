package com.bitmeisters.fleetsafe.platform.evaluation.application.internal.queryservices;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.Evaluation;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.OperationalAuthorization;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries.GetEvaluatedInspectionsByVehicleIdQuery;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.AuthorizationStatus;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.repositories.EvaluationRepository;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.repositories.OperationalAuthorizationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EvaluatedInspectionQueryServiceImplTest {

    @Mock
    private OperationalAuthorizationRepository operationalAuthorizationRepository;

    @Mock
    private EvaluationRepository evaluationRepository;

    @InjectMocks
    private EvaluatedInspectionQueryServiceImpl evaluatedInspectionQueryService;

    private final VehicleId vehicleId = new VehicleId(UUID.randomUUID());

    private Evaluation evaluation(UUID id, InspectionId inspectionId, Instant evaluatedAt) {
        return Evaluation.restore(id, inspectionId, evaluatedAt, null, List.of(), evaluatedAt, evaluatedAt);
    }

    private OperationalAuthorization authorization(UUID evaluationId, AuthorizationStatus status, boolean override, Instant authorizedAt) {
        return OperationalAuthorization.restore(UUID.randomUUID(), evaluationId, vehicleId, status, override,
                override ? "Urgent delivery" : null, null, authorizedAt, null, authorizedAt, authorizedAt);
    }

    @Test
    void givesTheStatusThatEachEvaluationIssuedNewestFirst() {
        var olderInspection = new InspectionId(UUID.randomUUID());
        var newerInspection = new InspectionId(UUID.randomUUID());
        var olderEvaluation = evaluation(UUID.randomUUID(), olderInspection, Instant.parse("2026-11-30T10:00:00Z"));
        var newerEvaluation = evaluation(UUID.randomUUID(), newerInspection, Instant.parse("2026-12-01T10:00:00Z"));
        when(operationalAuthorizationRepository.findAllByVehicleIdOrderByAuthorizedAtDesc(vehicleId)).thenReturn(List.of(
                authorization(newerEvaluation.getId(), AuthorizationStatus.OBSERVED, false, Instant.parse("2026-12-01T10:00:01Z")),
                authorization(olderEvaluation.getId(), AuthorizationStatus.ENABLED, false, Instant.parse("2026-11-30T10:00:01Z"))));
        when(evaluationRepository.findAllById(List.of(newerEvaluation.getId(), olderEvaluation.getId())))
                .thenReturn(List.of(olderEvaluation, newerEvaluation));

        var result = evaluatedInspectionQueryService.handle(new GetEvaluatedInspectionsByVehicleIdQuery(vehicleId));

        assertThat(result).hasSize(2);
        assertThat(result.get(0).inspectionId()).isEqualTo(newerInspection);
        assertThat(result.get(0).status()).isEqualTo(AuthorizationStatus.OBSERVED);
        assertThat(result.get(1).inspectionId()).isEqualTo(olderInspection);
        assertThat(result.get(1).status()).isEqualTo(AuthorizationStatus.ENABLED);
    }

    @Test
    void keepsTheStatusOfTheEvaluationWhenItsBlockWasLifted() {
        var inspection = new InspectionId(UUID.randomUUID());
        var evaluation = evaluation(UUID.randomUUID(), inspection, Instant.parse("2026-12-01T10:00:00Z"));
        when(operationalAuthorizationRepository.findAllByVehicleIdOrderByAuthorizedAtDesc(vehicleId)).thenReturn(List.of(
                authorization(evaluation.getId(), AuthorizationStatus.ENABLED, true, Instant.parse("2026-12-01T12:00:00Z")),
                authorization(evaluation.getId(), AuthorizationStatus.NOT_ENABLED, false, Instant.parse("2026-12-01T10:00:01Z"))));
        when(evaluationRepository.findAllById(List.of(evaluation.getId()))).thenReturn(List.of(evaluation));

        var result = evaluatedInspectionQueryService.handle(new GetEvaluatedInspectionsByVehicleIdQuery(vehicleId));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).inspectionId()).isEqualTo(inspection);
        assertThat(result.get(0).status()).isEqualTo(AuthorizationStatus.NOT_ENABLED);
    }

    @Test
    void givesNothingWhenTheVehicleWasNeverEvaluated() {
        when(operationalAuthorizationRepository.findAllByVehicleIdOrderByAuthorizedAtDesc(vehicleId)).thenReturn(List.of());
        when(evaluationRepository.findAllById(List.of())).thenReturn(List.of());

        assertThat(evaluatedInspectionQueryService.handle(new GetEvaluatedInspectionsByVehicleIdQuery(vehicleId))).isEmpty();
    }
}
