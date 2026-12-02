package com.bitmeisters.fleetsafe.platform.incident.domain.model.aggregates;

import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.ReportIncidentCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentOrigin;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentSeverity;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncidentTest {

    private Incident newIncident() {
        return new Incident(new ReportIncidentCommand(
                UUID.randomUUID(), UUID.randomUUID(), null, IncidentOrigin.OPERATION,
                "The brakes make noise.", IncidentSeverity.HIGH, UUID.randomUUID()));
    }

    private Instant afterReport(Incident incident) {
        return incident.getReportedAt().plusSeconds(60);
    }

    @Test
    void startsRegistered() {
        assertEquals(IncidentStatus.REGISTERED, newIncident().getStatus());
    }

    @Test
    void goesFromRegisteredToInReviewToResolved() {
        var incident = newIncident();

        incident.startReview();
        assertEquals(IncidentStatus.IN_REVIEW, incident.getStatus());

        incident.resolve("REPAIRED", afterReport(incident));
        assertEquals(IncidentStatus.RESOLVED, incident.getStatus());
    }

    @Test
    void cannotBeResolvedBeforeItIsReviewed() {
        var incident = newIncident();

        var exception = assertThrows(IllegalStateException.class,
                () -> incident.resolve("REPAIRED", afterReport(incident)));

        assertEquals("incident.error.invalid-status", exception.getMessage());
        assertEquals(IncidentStatus.REGISTERED, incident.getStatus());
    }

    @Test
    void cannotBeReviewedTwice() {
        var incident = newIncident();
        incident.startReview();

        assertThrows(IllegalStateException.class, incident::startReview);
    }

    @Test
    void cannotBeReviewedOnceResolved() {
        var incident = newIncident();
        incident.startReview();
        incident.resolve("REPAIRED", afterReport(incident));

        assertThrows(IllegalStateException.class, incident::startReview);
    }

    @Test
    void cannotBeResolvedTwice() {
        var incident = newIncident();
        incident.startReview();
        incident.resolve("REPAIRED", afterReport(incident));

        assertThrows(IllegalStateException.class,
                () -> incident.resolve("REPAIRED", afterReport(incident)));
    }
}