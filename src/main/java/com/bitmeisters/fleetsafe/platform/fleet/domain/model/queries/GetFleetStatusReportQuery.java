package com.bitmeisters.fleetsafe.platform.fleet.domain.model.queries;

import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.CompanyId;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.FleetId;

/**
 * Status report of the vehicles of a company. When a fleet is given, only its vehicles are reported.
 */
public record GetFleetStatusReportQuery(CompanyId companyId, FleetId fleetId) {

    public GetFleetStatusReportQuery {
        if (companyId == null) throw new IllegalArgumentException("fleet.error.company-id.required");
    }
}