package com.freelancepilot.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record Mission(
        UUID id,
        UUID userId,
        String clientName,
        BigDecimal dailyRate,
        BigDecimal plannedDays,
        BigDecimal completedDays,
        LocalDate expectedPaymentDate,
        MissionStatus status,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
    public Mission {
        if (userId == null) {
            throw new IllegalArgumentException("userId is required");
        }
        if (clientName == null || clientName.isBlank()) {
            throw new IllegalArgumentException("clientName is required");
        }
        if (dailyRate == null || dailyRate.signum() < 0) {
            throw new IllegalArgumentException("dailyRate must be >= 0");
        }
        if (plannedDays == null || plannedDays.signum() < 0) {
            throw new IllegalArgumentException("plannedDays must be >= 0");
        }
        if (completedDays == null) {
            completedDays = BigDecimal.ZERO;
        }
        if (completedDays.signum() < 0) {
            throw new IllegalArgumentException("completedDays must be >= 0");
        }
        if (status == null) {
            throw new IllegalArgumentException("status is required");
        }
    }

    public BigDecimal forecastedRevenue() {
        return dailyRate.multiply(plannedDays).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal realizedRevenue() {
        return dailyRate.multiply(completedDays).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isCashed() {
        return status == MissionStatus.PAID;
    }

    public boolean contributesToForecast() {
        return status == MissionStatus.DRAFT
                || status == MissionStatus.IN_PROGRESS
                || status == MissionStatus.INVOICED;
    }
}
