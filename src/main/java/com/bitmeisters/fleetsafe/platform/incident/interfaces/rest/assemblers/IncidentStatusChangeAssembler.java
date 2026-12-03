package com.bitmeisters.fleetsafe.platform.incident.interfaces.rest.assemblers;

import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.IncidentStatusChange;
import com.bitmeisters.fleetsafe.platform.incident.interfaces.rest.resources.IncidentStatusChangeResource;

import java.util.UUID;
import java.util.function.Function;

public class IncidentStatusChangeAssembler {

    private final Function<UUID, String> nameOf;

    public IncidentStatusChangeAssembler(Function<UUID, String> nameOf) {
        this.nameOf = nameOf;
    }

    public IncidentStatusChangeResource toResourceFromEntity(IncidentStatusChange entity) {
        return new IncidentStatusChangeResource(
                entity.getId(),
                entity.getIncidentId(),
                entity.getFromStatus(),
                entity.getToStatus(),
                entity.getChangedBy(),
                nameOf.apply(entity.getChangedBy()),
                entity.getChangedAt()
        );
    }
}