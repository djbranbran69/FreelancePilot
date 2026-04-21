package com.freelancepilot.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DashboardSnapshot(
        LocalDate periodStart,
        LocalDate periodEnd,
        BigDecimal cashedRevenue,        // CA encaissé
        BigDecimal forecastedRevenue,    // CA prévisionnel (en cours + facturé)
        BigDecimal estimatedCharges,     // provision charges sur l'encaissé
        BigDecimal netAvailable,         // cashedRevenue - estimatedCharges
        BigDecimal yearToDateRevenue,
        BigDecimal microCeiling,
        BigDecimal ceilingUsageRatio     // 0..1 : part du plafond utilisée
) {
}
