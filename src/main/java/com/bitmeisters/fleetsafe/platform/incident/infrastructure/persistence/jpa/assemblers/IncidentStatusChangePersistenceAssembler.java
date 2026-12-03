package com.bitmeisters.fleetsafe.platform.incident.infrastructure.persistence.jpa.assemblers;

import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.IncidentStatusChange;
import com.bitmeisters.fleetsafe.platform.incident.infrastructure.persistence.jpa.entities.IncidentStatusChangePersistenceEntity;

public class IncidentStatusChangePersistenceAssembler {

    private IncidentStatusChangePersistenceAssembler() {
    }

    public static IncidentStatusChange toDomainFromPersistence(
            IncidentStatusChangePersistenceEntity entity) {
        if (entity == null) {
            return null;
        }

        return IncidentStatusChange.restore(
                entity.getId(),
                entity.getIncidentId(),
                entity.getFromStatus(),
                entity.getToStatus(),
                entity.getChangedBy(),
                entity.getChangedAt());
    }

    public static IncidentStatusChangePersistenceEntity toPersistenceFromDomain(
            IncidentStatusChange change) {
        if (change == null) {
            return null;
        }

        var entity = new IncidentStatusChangePersistenceEntity();

        if (change.getId() != null) {
            entity.setId(change.getId());
        }

        entity.setIncidentId(change.getIncidentId());
        entity.setFromStatus(change.getFromStatus());
        entity.setToStatus(change.getToStatus());
        entity.setChangedBy(change.getChangedBy());
        entity.setChangedAt(change.getChangedAt());

        return entity;
    }
}