package com.bitmeisters.fleetsafe.platform.fleet.application.internal.outboundservices.acl;

import com.bitmeisters.fleetsafe.platform.documentation.interfaces.acl.DocumentationContextFacade;
import com.bitmeisters.fleetsafe.platform.fleet.application.queryservices.FleetStatusReport;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

/**
 * Anti-corruption layer towards Vehicle Documentation, which keeps the documents of the vehicles.
 */
@Service("fleetExternalDocumentationService")
public class ExternalDocumentationService {

    private final DocumentationContextFacade documentationContextFacade;

    public ExternalDocumentationService(DocumentationContextFacade documentationContextFacade) {
        this.documentationContextFacade = documentationContextFacade;
    }

    public List<FleetStatusReport.DocumentAlert> documentAlertsOf(UUID vehicleId) {
        return documentationContextFacade.fetchDocumentAlertsByVehicleId(vehicleId).stream()
                .map(document -> new FleetStatusReport.DocumentAlert(document.documentId(), document.documentType(),
                        document.number(), document.expirationDate(), document.status()))
                .toList();
    }
}