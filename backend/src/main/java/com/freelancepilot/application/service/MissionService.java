package com.freelancepilot.application.service;

import com.freelancepilot.domain.exception.MissionNotFoundException;
import com.freelancepilot.domain.model.Mission;
import com.freelancepilot.domain.port.in.MissionUseCase;
import com.freelancepilot.domain.port.out.Clock;
import com.freelancepilot.domain.port.out.MissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class MissionService implements MissionUseCase {

    private final MissionRepository missions;
    private final Clock clock;

    public MissionService(MissionRepository missions, Clock clock) {
        this.missions = missions;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Mission create(UUID userId, UpsertMissionCommand command) {
        Instant now = clock.now();
        Mission mission = new Mission(
                UUID.randomUUID(),
                userId,
                command.clientName(),
                command.dailyRate(),
                command.plannedDays(),
                command.completedDays() != null ? command.completedDays() : BigDecimal.ZERO,
                command.expectedPaymentDate(),
                command.status(),
                command.notes(),
                now,
                now
        );
        return missions.save(mission);
    }

    @Override
    @Transactional
    public Mission update(UUID userId, UUID missionId, UpsertMissionCommand command) {
        Mission existing = missions.findByIdAndUserId(missionId, userId)
                .orElseThrow(() -> new MissionNotFoundException(missionId));
        Mission updated = new Mission(
                existing.id(),
                existing.userId(),
                command.clientName(),
                command.dailyRate(),
                command.plannedDays(),
                command.completedDays() != null ? command.completedDays() : BigDecimal.ZERO,
                command.expectedPaymentDate(),
                command.status(),
                command.notes(),
                existing.createdAt(),
                clock.now()
        );
        return missions.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public Mission get(UUID userId, UUID missionId) {
        return missions.findByIdAndUserId(missionId, userId)
                .orElseThrow(() -> new MissionNotFoundException(missionId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Mission> list(UUID userId) {
        return missions.findAllByUserId(userId);
    }

    @Override
    @Transactional
    public void delete(UUID userId, UUID missionId) {
        Mission existing = missions.findByIdAndUserId(missionId, userId)
                .orElseThrow(() -> new MissionNotFoundException(missionId));
        missions.deleteByIdAndUserId(existing.id(), userId);
    }
}
