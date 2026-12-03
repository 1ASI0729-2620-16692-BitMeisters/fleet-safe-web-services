package com.bitmeisters.fleetsafe.platform.evaluation.application.internal.queryservices;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.Evaluation;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.OperationalAuthorization;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries.GetVehicleStatusHistoryQuery;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.AuthorizationStatus;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.StatusChangeOrigin;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleStatusChange;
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
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleStatusHistoryQueryServiceImplTest {

    @Mock
    private OperationalAuthorizationRepository operationalAuthorizationRepository;

    @Mock
    private EvaluationRepository evaluationRepository;

    @InjectMocks
    private VehicleStatusHistoryQueryServiceImpl vehicleStatusHistoryQueryService;

    private final VehicleId vehicleId = new VehicleId(UUID.randomUUID());
    private final UUID supervisor = UUID.randomUUID();

    private Evaluation evaluation(InspectionId inspectionId, Instant evaluatedAt) {
        return Evaluation.restore(UUID.randomUUID(), inspectionId, evaluatedAt, null, List.of(), evaluatedAt, evaluatedAt);
    }

    private OperationalAuthorization authorization(Evaluation evaluation, AuthorizationStatus status, boolean override, String reason,
                                                   UUID authorizedBy, Instant authorizedAt) {
        return OperationalAuthorization.restore(UUID.randomUUID(), evaluation.getId(), vehicleId, status, override,
                reason, authorizedBy, authorizedAt, null, authorizedAt, authorizedAt);
    }

    @Test
    void tellsWhatChangedTheStatusAndWhatItWasBeforeNewestFirst() {
        var inspection = new InspectionId(UUID.randomUUID());
        var firstEvaluation = evaluation(inspection, Instant.parse("2026-11-28T08:00:00Z"));
        var reevaluation = evaluation(inspection, Instant.parse("2026-11-30T08:00:00Z"));
        var evaluated = authorization(firstEvaluation, AuthorizationStatus.NOT_ENABLED, false, null, null, Instant.parse("2026-11-28T08:00:01Z"));
        var lifted = authorization(firstEvaluation, AuthorizationStatus.ENABLED, true, "Urgent delivery", supervisor, Instant.parse("2026-11-29T09:00:00Z"));
        var reevaluated = authorization(reevaluation, AuthorizationStatus.OBSERVED, false, null, null, Instant.parse("2026-11-30T08:00:01Z"));
        when(operationalAuthorizationRepository.findAllByVehicleIdOrderByAuthorizedAtDesc(vehicleId))
                .thenReturn(List.of(reevaluated, lifted, evaluated));
        when(evaluationRepository.findAllById(anyCollection())).thenReturn(List.of(firstEvaluation, reevaluation));

        var history = vehicleStatusHistoryQueryService.handle(new GetVehicleStatusHistoryQuery(vehicleId));

        assertThat(history).extracting(VehicleStatusChange::origin)
                .containsExactly(StatusChangeOrigin.REEVALUATION, StatusChangeOrigin.BLOCK_LIFT, StatusChangeOrigin.INSPECTION);
        assertThat(history).extracting(VehicleStatusChange::previousStatus)
                .containsExactly(AuthorizationStatus.ENABLED, AuthorizationStatus.NOT_ENABLED, null);
        assertThat(history).extracting(VehicleStatusChange::status)
                .containsExactly(AuthorizationStatus.OBSERVED, AuthorizationStatus.ENABLED, AuthorizationStatus.NOT_ENABLED);
        assertThat(history.get(1).reason()).isEqualTo("Urgent delivery");
        assertThat(history.get(1).changedBy()).isEqualTo(supervisor);
        assertThat(history).extracting(VehicleStatusChange::inspectionId).containsOnly(inspection);
    }

    @Test
    void treatsTheEvaluationOfEachNewInspectionAsAnInspection() {
        var monday = evaluation(new InspectionId(UUID.randomUUID()), Instant.parse("2026-11-30T08:00:00Z"));
        var tuesday = evaluation(new InspectionId(UUID.randomUUID()), Instant.parse("2026-12-01T08:00:00Z"));
        when(operationalAuthorizationRepository.findAllByVehicleIdOrderByAuthorizedAtDesc(vehicleId)).thenReturn(List.of(
                authorization(tuesday, AuthorizationStatus.ENABLED, false, null, null, Instant.parse("2026-12-01T08:00:01Z")),
                authorization(monday, AuthorizationStatus.OBSERVED, false, null, null, Instant.parse("2026-11-30T08:00:01Z"))));
        when(evaluationRepository.findAllById(anyCollection())).thenReturn(List.of(monday, tuesday));

        var history = vehicleStatusHistoryQueryService.handle(new GetVehicleStatusHistoryQuery(vehicleId));

        assertThat(history).extracting(VehicleStatusChange::origin)
                .containsExactly(StatusChangeOrigin.INSPECTION, StatusChangeOrigin.INSPECTION);
        assertThat(history.get(0).previousStatus()).isEqualTo(AuthorizationStatus.OBSERVED);
    }

    @Test
    void givesAnEmptyHistoryForAVehicleThatWasNeverEvaluated() {
        when(operationalAuthorizationRepository.findAllByVehicleIdOrderByAuthorizedAtDesc(vehicleId)).thenReturn(List.of());
        when(evaluationRepository.findAllById(anyCollection())).thenReturn(List.of());

        assertThat(vehicleStatusHistoryQueryService.handle(new GetVehicleStatusHistoryQuery(vehicleId))).isEmpty();
    }
}
