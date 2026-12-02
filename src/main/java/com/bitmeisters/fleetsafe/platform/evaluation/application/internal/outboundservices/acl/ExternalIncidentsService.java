package com.bitmeisters.fleetsafe.platform.evaluation.application.internal.outboundservices.acl;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.IncidentCorrection;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.IncidentId;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.incident.interfaces.acl.IncidentsContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ExternalIncidentsService {
    private final IncidentsContextFacade incidentsContextFacade;

    public ExternalIncidentsService(IncidentsContextFacade incidentsContextFacade) {
        this.incidentsContextFacade = incidentsContextFacade;
    }

    public Optional<IncidentCorrection> correctionOf(IncidentId incidentId){
        return incidentsContextFacade.fetchIncidentCorrection(incidentId.value())
                .map(data -> new IncidentCorrection(
                        new IncidentId(data.incidentId()),
                        new VehicleId(data.vehicleId()),
                        data.incidentOpen(),
                        data.correctionCompleted()));
    }
}
