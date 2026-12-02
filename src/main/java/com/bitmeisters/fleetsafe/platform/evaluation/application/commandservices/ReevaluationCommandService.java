package com.bitmeisters.fleetsafe.platform.evaluation.application.commandservices;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.OperationalAuthorization;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.commands.ReevaluateVehicleCommand;
import com.bitmeisters.fleetsafe.platform.shared.application.patterns.Result;

public interface ReevaluationCommandService {
    Result<OperationalAuthorization, ReevaluationCommandFailure> handle(ReevaluateVehicleCommand command);
}
