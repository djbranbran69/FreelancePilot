package com.freelancepilot.infrastructure.persistence.mapper;

import com.freelancepilot.domain.model.Mission;
import com.freelancepilot.infrastructure.persistence.entity.MissionEntity;

public final class MissionEntityMapper {
    private MissionEntityMapper() {}

    public static MissionEntity toEntity(Mission m) {
        return new MissionEntity(
                m.id(),
                m.userId(),
                m.clientName(),
                m.dailyRate(),
                m.plannedDays(),
                m.completedDays(),
                m.expectedPaymentDate(),
                m.status(),
                m.notes(),
                m.createdAt(),
                m.updatedAt()
        );
    }

    public static Mission toDomain(MissionEntity e) {
        return new Mission(
                e.getId(),
                e.getUserId(),
                e.getClientName(),
                e.getDailyRate(),
                e.getPlannedDays(),
                e.getCompletedDays(),
                e.getExpectedPaymentDate(),
                e.getStatus(),
                e.getNotes(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
