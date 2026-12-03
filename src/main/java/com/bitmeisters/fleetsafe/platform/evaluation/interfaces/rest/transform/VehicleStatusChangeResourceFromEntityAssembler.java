package com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.transform;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleStatusChange;
import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.rest.resources.VehicleStatusChangeResource;

public class VehicleStatusChangeResourceFromEntityAssembler {

    public static VehicleStatusChangeResource toResourceFromEntity(VehicleStatusChange entity) {
        return new VehicleStatusChangeResource(
                entity.authorizationId(),
                entity.inspectionId() == null ? null : entity.inspectionId().value(),
                entity.origin().name(),
                entity.previousStatus() == null ? null : entity.previousStatus().name(),
                entity.status().name(),
                entity.reason(),
                entity.changedBy(),
                entity.changedAt());
    }
}
