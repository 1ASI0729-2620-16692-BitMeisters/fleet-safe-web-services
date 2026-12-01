package com.bitmeisters.fleetsafe.platform.fleet.application.internal.eventhandlers;

import com.bitmeisters.fleetsafe.platform.evaluation.interfaces.events.VehicleOperationalStatusChangedIntegrationEvent;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleId;
import com.bitmeisters.fleetsafe.platform.fleet.domain.model.valueobjects.VehicleStatus;
import com.bitmeisters.fleetsafe.platform.fleet.domain.repositories.VehicleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Keeps the status of a vehicle equal to the one of its latest operational authorization.
 * It runs inside the transaction that creates the authorization, so both change together.
 */
@Slf4j
@Service
public class VehicleOperationalStatusChangedIntegrationEventHandler {

    private final VehicleRepository vehicleRepository;

    public VehicleOperationalStatusChangedIntegrationEventHandler(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @EventListener
    public void on(VehicleOperationalStatusChangedIntegrationEvent event) {
        vehicleRepository.findById(new VehicleId(event.vehicleId())).ifPresentOrElse(
                vehicle -> {
                    vehicle.reflectOperationalStatus(VehicleStatus.valueOf(event.status()));
                    vehicleRepository.save(vehicle);
                    log.info("Vehicle status updated: vehicleId={}, status={}", event.vehicleId(), event.status());
                },
                () -> log.warn("Vehicle not found while updating its status: vehicleId={}", event.vehicleId()));
    }
}
