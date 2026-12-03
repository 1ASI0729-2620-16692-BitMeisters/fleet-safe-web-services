package com.bitmeisters.fleetsafe.platform.evaluation.application.queryservices;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.queries.GetVehicleStatusHistoryQuery;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleStatusChange;

import java.util.List;

public interface VehicleStatusHistoryQueryService {

    List<VehicleStatusChange> handle(GetVehicleStatusHistoryQuery query);
}
