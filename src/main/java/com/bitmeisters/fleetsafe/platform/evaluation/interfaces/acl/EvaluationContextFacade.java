package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.acl;

import java.util.List;
import java.util.UUID;

public interface EvaluationContextFacade {

    List<String> fetchBlockingCausesByVehicleId(UUID vehicleId);
}