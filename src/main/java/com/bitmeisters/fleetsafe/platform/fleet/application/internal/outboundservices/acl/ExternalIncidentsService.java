package com.bitmeisters.fleetsafe.platform.fleet.application.internal.outboundservices.acl;

import com.bitmeisters.fleetsafe.platform.fleet.application.queryservices.FleetStatusReport;
import com.bitmeisters.fleetsafe.platform.incident.interfaces.acl.IncidentsContextFacade;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;


@Service("fleetExternalIncidentsService")
public class ExternalIncidentsService {

    private final IncidentsContextFacade incidentsContextFacade;

    public ExternalIncidentsService(IncidentsContextFacade incidentsContextFacade) {
        this.incidentsContextFacade = incidentsContextFacade;
    }

    public List<FleetStatusReport.OpenIncident> openIncidentsOf(UUID vehicleId) {
        return incidentsContextFacade.fetchOpenIncidentsByVehicleId(vehicleId).stream()
                .map(incident -> new FleetStatusReport.OpenIncident(incident.incidentId(), incident.severity(),
                        incident.status(), incident.description(), incident.reportedAt()))
                .toList();
    }
}