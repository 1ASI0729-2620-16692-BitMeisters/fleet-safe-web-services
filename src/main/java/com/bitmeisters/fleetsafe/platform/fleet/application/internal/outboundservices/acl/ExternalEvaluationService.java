package com.bitmeisters.fleetsafe.platform.fleet.application.internal.outboundservices.acl;

import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.acl.EvaluationContextFacade;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service("fleetExternalEvaluationService")
public class ExternalEvaluationService {

    private final EvaluationContextFacade evaluationContextFacade;

    public ExternalEvaluationService(EvaluationContextFacade evaluationContextFacade) {
        this.evaluationContextFacade = evaluationContextFacade;
    }

    public List<String> blockingCausesOf(UUID vehicleId) {
        return evaluationContextFacade.fetchBlockingCausesByVehicleId(vehicleId);
    }
}