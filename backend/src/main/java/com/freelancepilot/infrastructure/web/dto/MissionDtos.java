package com.freelancepilot.infrastructure.web.dto;

import com.freelancepilot.domain.model.Mission;
import com.freelancepilot.domain.model.MissionStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class MissionDtos {
    private MissionDtos() {}

    public record UpsertMissionRequest(
            @NotBlank String clientName,
            @NotNull @DecimalMin("0.0") BigDecimal dailyRate,
            @NotNull @DecimalMin("0.0") BigDecimal plannedDays,
            @DecimalMin("0.0") BigDecimal completedDays,
            LocalDate expectedPaymentDate,
            @NotNull MissionStatus status,
            String notes
    ) {}

    public record MissionResponse(
            UUID id,
            String clientName,
            BigDecimal dailyRate,
            BigDecimal plannedDays,
            BigDecimal completedDays,
            LocalDate expectedPaymentDate,
            MissionStatus status,
            String notes,
            BigDecimal forecastedRevenue,
            BigDecimal realizedRevenue,
            Instant createdAt,
            Instant updatedAt
    ) {
        public static MissionResponse from(Mission m) {
            return new MissionResponse(
                    m.id(),
                    m.clientName(),
                    m.dailyRate(),
                    m.plannedDays(),
                    m.completedDays(),
                    m.expectedPaymentDate(),
                    m.status(),
                    m.notes(),
                    m.forecastedRevenue(),
                    m.realizedRevenue(),
                    m.createdAt(),
                    m.updatedAt()
            );
        }
    }
}
