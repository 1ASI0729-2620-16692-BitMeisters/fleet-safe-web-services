package com.bitmeisters.fleetsafe.platform.fleet.application.queryservices;

import com.bitmeisters.fleetsafe.platform.fleet.domain.model.queries.GetFleetStatusReportQuery;
import java.util.Optional;

public interface FleetStatusReportQueryService {

    /**
     * Empty when the query names a fleet that the company does not have.
     */
    Optional<FleetStatusReport> handle(GetFleetStatusReportQuery query);
}