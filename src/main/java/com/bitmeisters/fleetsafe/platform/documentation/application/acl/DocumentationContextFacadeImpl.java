package com.bitmeisters.fleetsafe.platform.documentation.application.acl;

import com.bitmeisters.fleetsafe.platform.documentation.application.queryservices.DocumentTypeQueryService;
import com.bitmeisters.fleetsafe.platform.documentation.application.queryservices.VehicleDocumentQueryService;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.queries.GetDocumentTypesQuery;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.queries.GetDocumentsByVehicleIdQuery;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.valueobjects.DocumentStatus;
import com.bitmeisters.fleetsafe.platform.documentation.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.documentation.interfaces.acl.DocumentAlertData;
import com.bitmeisters.fleetsafe.platform.documentation.infrastructure.acl.DocumentationContextFacade;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentationContextFacadeImpl implements DocumentationContextFacade {

    private final VehicleDocumentQueryService vehicleDocumentQueryService;
    private final DocumentTypeQueryService documentTypeQueryService;

    public DocumentationContextFacadeImpl(VehicleDocumentQueryService vehicleDocumentQueryService,
                                          DocumentTypeQueryService documentTypeQueryService) {
        this.vehicleDocumentQueryService = vehicleDocumentQueryService;
        this.documentTypeQueryService = documentTypeQueryService;
    }

    @Override
    public List<DocumentAlertData> fetchDocumentAlertsByVehicleId(UUID vehicleId) {
        var alerts = vehicleDocumentQueryService.handle(new GetDocumentsByVehicleIdQuery(new VehicleId(vehicleId))).stream()
                .filter(document -> document.getStatus() != DocumentStatus.VALID)
                .toList();
        if (alerts.isEmpty()) return List.of();
        var typeNames = documentTypeQueryService.handle(new GetDocumentTypesQuery()).stream()
                .collect(Collectors.toMap(type -> type.getId(), type -> type.getName().value()));
        return alerts.stream()
                .map(document -> new DocumentAlertData(
                        document.getId(),
                        typeNames.get(document.getDocumentTypeId().value()),
                        document.getNumber().value(),
                        document.getValidityPeriod().expirationDate(),
                        document.getStatus().name()))
                .toList();
    }
}