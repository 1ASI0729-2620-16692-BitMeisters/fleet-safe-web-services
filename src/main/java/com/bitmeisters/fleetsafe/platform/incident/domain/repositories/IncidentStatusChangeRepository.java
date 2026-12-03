package com.bitmeisters.fleetsafe.platform.incident.domain.repositories;

import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.IncidentStatusChange;

import java.util.List;
import java.util.UUID;

public interface IncidentStatusChangeRepository {

    List<IncidentStatusChange> findAllByIncidentIdOrderByChangedAtDesc(UUID incidentId);

    IncidentStatusChange save(IncidentStatusChange change);
}