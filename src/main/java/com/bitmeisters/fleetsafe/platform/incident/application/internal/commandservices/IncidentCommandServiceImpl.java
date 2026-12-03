package com.bitmeisters.fleetsafe.platform.incident.application.internal.commandservices;

import com.bitmeisters.fleetsafe.platform.incident.application.commandservices.IncidentCommandFailure;
import com.bitmeisters.fleetsafe.platform.incident.application.commandservices.IncidentCommandService;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.aggregates.Incident;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.AddIncidentFollowUpCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.AttachCorrectiveActionEvidenceCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.CompleteRepairCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.DeleteIncidentCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.RegisterCorrectiveActionCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.ReportIncidentCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.valueobjects.IncidentStatus;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.ScheduleRepairCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.UpdateIncidentCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.commands.UpdateIncidentStatusCommand;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.CorrectiveAction;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.IncidentFollowUp;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.Repair;
import com.bitmeisters.fleetsafe.platform.incident.domain.repositories.CorrectiveActionRepository;
import com.bitmeisters.fleetsafe.platform.incident.domain.repositories.IncidentFollowUpRepository;
import com.bitmeisters.fleetsafe.platform.incident.domain.repositories.IncidentRepository;
import com.bitmeisters.fleetsafe.platform.incident.domain.repositories.IncidentTypeRepository;
import com.bitmeisters.fleetsafe.platform.incident.domain.repositories.RepairRepository;
import com.bitmeisters.fleetsafe.platform.shared.application.patterns.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bitmeisters.fleetsafe.platform.incident.domain.model.entities.IncidentStatusChange;
import com.bitmeisters.fleetsafe.platform.incident.domain.repositories.IncidentStatusChangeRepository;
import com.bitmeisters.fleetsafe.platform.shared.domain.model.valueobjects.Timestamps;

@Service
public class IncidentCommandServiceImpl implements IncidentCommandService {

    private final IncidentRepository incidentRepository;
    private final IncidentTypeRepository incidentTypeRepository;
    private final CorrectiveActionRepository correctiveActionRepository;
    private final RepairRepository repairRepository;
    private final IncidentFollowUpRepository incidentFollowUpRepository;
    private final IncidentStatusChangeRepository incidentStatusChangeRepository;

    public IncidentCommandServiceImpl(
            IncidentRepository incidentRepository,
            IncidentTypeRepository incidentTypeRepository,
            CorrectiveActionRepository correctiveActionRepository,
            RepairRepository repairRepository,
            IncidentFollowUpRepository incidentFollowUpRepository,
            IncidentStatusChangeRepository incidentStatusChangeRepository) {

        this.incidentRepository = incidentRepository;
        this.incidentTypeRepository = incidentTypeRepository;
        this.correctiveActionRepository = correctiveActionRepository;
        this.repairRepository = repairRepository;
        this.incidentFollowUpRepository = incidentFollowUpRepository;
        this.incidentStatusChangeRepository = incidentStatusChangeRepository;
    }

    @Override
    @Transactional
    public Result<Incident, IncidentCommandFailure> handle(
            ReportIncidentCommand command) {

        if (incidentTypeRepository.findById(command.incidentTypeId()).isEmpty()) {
            return Result.failure(
                    new IncidentCommandFailure.UnknownIncidentType());
        }

        return Result.success(
                incidentRepository.save(new Incident(command)));
    }

    @Override
    @Transactional
    public Result<Incident, IncidentCommandFailure> handle(
            UpdateIncidentStatusCommand command) {

        var incidentOptional =
                incidentRepository.findById(command.incidentId());

        if (incidentOptional.isEmpty()) {
            return Result.failure(
                    new IncidentCommandFailure.NotFound());
        }

        var incident = incidentOptional.get();
        var previousStatus = incident.getStatus();

        try {
            if (command.status() == IncidentStatus.IN_REVIEW) {
                incident.startReview();
            } else if (command.status() == IncidentStatus.RESOLVED) {
                incident.resolve(
                        command.resolutionType(),
                        command.resolvedAt());
            }

        } catch (IllegalStateException exception) {
            return Result.failure(
                    new IncidentCommandFailure.InvalidStatus());

        } catch (IllegalArgumentException exception) {
            return Result.failure(
                    new IncidentCommandFailure.InvalidData(
                            exception.getMessage()));
        }

        var saved = incidentRepository.save(incident);
        incidentStatusChangeRepository.save(
                new IncidentStatusChange(
                        saved.getId(),
                        previousStatus,
                        saved.getStatus(),
                        command.changedBy(),
                        Timestamps.now()));
        return Result.success(saved);
    }

    @Override
    @Transactional
    public Result<Incident, IncidentCommandFailure> handle(
            UpdateIncidentCommand command) {

        var incidentOptional =
                incidentRepository.findById(command.incidentId());

        if (incidentOptional.isEmpty()) {
            return Result.failure(new IncidentCommandFailure.NotFound());
        }

        if (incidentTypeRepository.findById(command.incidentTypeId()).isEmpty()) {
            return Result.failure(
                    new IncidentCommandFailure.UnknownIncidentType());
        }

        var incident = incidentOptional.get();

        try {
            incident.update(command);
        } catch (IllegalStateException exception) {
            return Result.failure(
                    new IncidentCommandFailure.InvalidStatus());
        } catch (IllegalArgumentException exception) {
            return Result.failure(
                    new IncidentCommandFailure.InvalidData(
                            exception.getMessage()));
        }

        return Result.success(incidentRepository.save(incident));
    }

    @Override
    @Transactional
    public Result<Incident, IncidentCommandFailure> handle(
            DeleteIncidentCommand command) {

        var incidentOptional =
                incidentRepository.findById(command.incidentId());

        if (incidentOptional.isEmpty()) {
            return Result.failure(new IncidentCommandFailure.NotFound());
        }

        incidentRepository.delete(incidentOptional.get());

        return Result.success(incidentOptional.get());
    }

    @Override
    @Transactional
    public Result<CorrectiveAction, IncidentCommandFailure> handle(
            RegisterCorrectiveActionCommand command) {

        var incidentOptional =
                incidentRepository.findById(command.incidentId());

        if (incidentOptional.isEmpty()) {
            return Result.failure(
                    new IncidentCommandFailure.NotFound());
        }

        var incident = incidentOptional.get();

        try {
            incident.assertCanRegisterCorrectiveAction();
        } catch (IllegalStateException exception) {
            return Result.failure(
                    new IncidentCommandFailure.InvalidStatus());
        }

        return Result.success(
                correctiveActionRepository.save(
                        new CorrectiveAction(command)));
    }

    @Override
    @Transactional
    public Result<CorrectiveAction, IncidentCommandFailure> handle(
            AttachCorrectiveActionEvidenceCommand command) {

        var actionOptional =
                correctiveActionRepository.findById(
                                command.correctiveActionId())
                        .filter(action ->
                                action.getIncidentId().equals(
                                        command.incidentId()));

        if (actionOptional.isEmpty()) {
            return Result.failure(new IncidentCommandFailure.NotFound());
        }

        var action = actionOptional.get();
        action.attachEvidence(command.evidenceUrl());

        return Result.success(
                correctiveActionRepository.save(action));
    }

    @Override
    @Transactional
    public Result<Repair, IncidentCommandFailure> handle(
            ScheduleRepairCommand command) {

        if (incidentRepository.findById(command.incidentId()).isEmpty()) {
            return Result.failure(new IncidentCommandFailure.NotFound());
        }

        return Result.success(
                repairRepository.save(new Repair(command)));
    }

    @Override
    @Transactional
    public Result<Repair, IncidentCommandFailure> handle(
            CompleteRepairCommand command) {

        var repairOptional =
                repairRepository.findById(command.repairId());

        if (repairOptional.isEmpty()) {
            return Result.failure(
                    new IncidentCommandFailure.NotFound());
        }

        var repair = repairOptional.get();

        if (!repair.getIncidentId().equals(command.incidentId())) {
            return Result.failure(
                    new IncidentCommandFailure.NotFound());
        }

        try {
            repair.complete(command.finishedAt());
        } catch (IllegalStateException exception) {
            return Result.failure(
                    new IncidentCommandFailure.InvalidStatus());
        } catch (IllegalArgumentException exception) {
            return Result.failure(
                    new IncidentCommandFailure.InvalidData(
                            exception.getMessage()));
        }

        return Result.success(
                repairRepository.save(repair));
    }

    @Override
    @Transactional
    public Result<IncidentFollowUp, IncidentCommandFailure> handle(
            AddIncidentFollowUpCommand command) {

        if (incidentRepository.findById(command.incidentId()).isEmpty()) {
            return Result.failure(new IncidentCommandFailure.NotFound());
        }

        return Result.success(
                incidentFollowUpRepository.save(
                        new IncidentFollowUp(command)));
    }
}