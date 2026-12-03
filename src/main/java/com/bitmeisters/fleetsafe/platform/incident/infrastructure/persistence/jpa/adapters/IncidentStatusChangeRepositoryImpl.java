package com.bitmeisters.fleetsafe.platform.incident.infrastructure.persistence.jpa.adapters;

import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.IncidentStatusChange;
import com.bitmeisters.fleetsafe.platform.incident.domain.repositories.IncidentStatusChangeRepository;
import com.bitmeisters.fleetsafe.platform.incident.infrastructure.persistence.jpa.assemblers.IncidentStatusChangePersistenceAssembler;
import com.bitmeisters.fleetsafe.platform.incident.infrastructure.persistence.jpa.repositories.IncidentStatusChangePersistenceRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class IncidentStatusChangeRepositoryImpl implements IncidentStatusChangeRepository {

    private final IncidentStatusChangePersistenceRepository persistenceRepository;

    public IncidentStatusChangeRepositoryImpl(
            IncidentStatusChangePersistenceRepository persistenceRepository) {
        this.persistenceRepository = persistenceRepository;
    }

    @Override
    public List<IncidentStatusChange> findAllByIncidentIdOrderByChangedAtDesc(UUID incidentId) {
        return persistenceRepository
                .findAllByIncidentIdOrderByChangedAtDesc(incidentId).stream()
                .map(IncidentStatusChangePersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public IncidentStatusChange save(IncidentStatusChange change) {
        var entity = IncidentStatusChangePersistenceAssembler.toPersistenceFromDomain(change);
        var saved = persistenceRepository.save(entity);
        return IncidentStatusChangePersistenceAssembler.toDomainFromPersistence(saved);
    }
}