package com.freelancepilot.domain.port.in;

import com.freelancepilot.domain.model.Mission;
import com.freelancepilot.domain.model.MissionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MissionUseCase {
    Mission create(UUID userId, UpsertMissionCommand command);
    Mission update(UUID userId, UUID missionId, UpsertMissionCommand command);
    Mission get(UUID userId, UUID missionId);
    List<Mission> list(UUID userId);
    void delete(UUID userId, UUID missionId);

    record UpsertMissionCommand(
            String clientName,
            BigDecimal dailyRate,
            BigDecimal plannedDays,
            BigDecimal completedDays,
            LocalDate expectedPaymentDate,
            MissionStatus status,
            String notes
    ) {}
}
