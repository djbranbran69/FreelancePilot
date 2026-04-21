package com.freelancepilot.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record Profile(
        UUID id,
        UUID userId,
        LegalStatus legalStatus,
        ActivityCategory activityCategory,
        BigDecimal defaultDailyRate,
        BigDecimal chargesRate,        // fraction 0..1 (ex : 0.22 = 22%)
        BigDecimal incomeTaxRate,      // fraction 0..1 pour versement libératoire, sinon 0
        boolean vatLiable,
        LocalDate activityStartDate,
        Instant createdAt,
        Instant updatedAt
) {
    public Profile {
        if (userId == null) {
            throw new IllegalArgumentException("userId is required");
        }
        if (legalStatus == null) {
            throw new IllegalArgumentException("legalStatus is required");
        }
        if (activityCategory == null) {
            throw new IllegalArgumentException("activityCategory is required");
        }
        if (defaultDailyRate == null || defaultDailyRate.signum() < 0) {
            throw new IllegalArgumentException("defaultDailyRate must be >= 0");
        }
        if (chargesRate == null
                || chargesRate.signum() < 0
                || chargesRate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("chargesRate must be between 0 and 1");
        }
        if (incomeTaxRate == null) {
            incomeTaxRate = BigDecimal.ZERO;
        }
        if (incomeTaxRate.signum() < 0 || incomeTaxRate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("incomeTaxRate must be between 0 and 1");
        }
        if (activityStartDate == null) {
            throw new IllegalArgumentException("activityStartDate is required");
        }
    }

    /**
     * Plafond de CA annuel selon la catégorie d'activité (barème 2024-2025).
     */
    public BigDecimal microCeiling() {
        return switch (activityCategory) {
            case BIC_VENTE -> new BigDecimal("188700");
            case BIC_SERVICES, BNC_LIBERAL -> new BigDecimal("77700");
        };
    }
}
