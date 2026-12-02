package com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects;

import java.util.UUID;

public record IncidentId(UUID value) {
    public IncidentId {
        if(value == null){
            throw new IllegalArgumentException("evaluation.error.incident-id.requiered");

        }
    }
}
