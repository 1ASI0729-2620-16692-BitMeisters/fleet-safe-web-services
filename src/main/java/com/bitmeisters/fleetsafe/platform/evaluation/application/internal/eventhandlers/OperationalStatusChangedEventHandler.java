package com.bitmeisters.fleetsafe.platform.evaluation.application.internal.eventhandlers;

import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.events.BlockLiftedEvent;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.events.InspectionEvaluatedEvent;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.AuthorizationStatus;
import com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.events.VehicleOperationalStatusChangedIntegrationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class OperationalStatusChangedEventHandler {

    private final ApplicationEventPublisher eventPublisher;

    public OperationalStatusChangedEventHandler(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    public void on(InspectionEvaluatedEvent event) {
        publish(event.vehicleId(), event.status());
    }

    @EventListener
    public void on(BlockLiftedEvent event) {
        publish(event.vehicleId(), event.status());
    }

    private void publish(VehicleId vehicleId, AuthorizationStatus status) {
        eventPublisher.publishEvent(
                new VehicleOperationalStatusChangedIntegrationEvent(vehicleId.value(), status.name()));
    }
}
