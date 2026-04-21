package com.freelancepilot.infrastructure.web.dto;

import com.freelancepilot.domain.model.DashboardSnapshot;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class DashboardDtos {
    private DashboardDtos() {}

    public record DashboardResponse(
            LocalDate periodStart,
            LocalDate periodEnd,
            BigDecimal cashedRevenue,
            BigDecimal forecastedRevenue,
            BigDecimal estimatedCharges,
            BigDecimal netAvailable,
            BigDecimal yearToDateRevenue,
            BigDecimal microCeiling,
            BigDecimal ceilingUsageRatio
    ) {
        public static DashboardResponse from(DashboardSnapshot s) {
            return new DashboardResponse(
                    s.periodStart(),
                    s.periodEnd(),
                    s.cashedRevenue(),
                    s.forecastedRevenue(),
                    s.estimatedCharges(),
                    s.netAvailable(),
                    s.yearToDateRevenue(),
                    s.microCeiling(),
                    s.ceilingUsageRatio()
            );
        }
    }
}
