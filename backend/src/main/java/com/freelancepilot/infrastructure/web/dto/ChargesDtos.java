package com.freelancepilot.infrastructure.web.dto;

import com.freelancepilot.domain.model.ChargesSimulation;

import java.math.BigDecimal;

public final class ChargesDtos {
    private ChargesDtos() {}

    public record ChargesSimulationResponse(
            BigDecimal revenueBase,
            BigDecimal urssafRate,
            BigDecimal urssafAmount,
            BigDecimal incomeTaxRate,
            BigDecimal incomeTaxAmount,
            BigDecimal cfeProvision,
            BigDecimal totalProvision,
            BigDecimal netAfterCharges
    ) {
        public static ChargesSimulationResponse from(ChargesSimulation s) {
            return new ChargesSimulationResponse(
                    s.revenueBase(),
                    s.urssafRate(),
                    s.urssafAmount(),
                    s.incomeTaxRate(),
                    s.incomeTaxAmount(),
                    s.cfeProvision(),
                    s.totalProvision(),
                    s.netAfterCharges()
            );
        }
    }
}
