package com.bitmeisters.fleetsafe.platform.documentation.infrastructure.acl;

import com.bitmeisters.fleetsafe.platform.documentation.interfaces.acl.DocumentAlertData;

import java.util.List;
import java.util.UUID;

public interface DocumentationContextFacade {


    List<DocumentAlertData> fetchDocumentAlertsByVehicleId(UUID vehicleId);
}