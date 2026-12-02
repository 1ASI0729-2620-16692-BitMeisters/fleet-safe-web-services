package com.bitmeisters.fleetsafe.platform.evaluation.domain.repositories;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.aggregates.Evaluation;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.InspectionId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EvaluationRepository {

    boolean existsByInspectionId(InspectionId inspectionId);

    Optional<Evaluation> findByInspectionId(InspectionId inspectionId);

    Optional<Evaluation> findById(UUID id);
    List<Evaluation> findAllById(Collection<UUID> ids);

    Evaluation save(Evaluation evaluation);
}
