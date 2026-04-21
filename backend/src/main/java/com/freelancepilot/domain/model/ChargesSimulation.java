package com.freelancepilot.domain.model;

import java.math.BigDecimal;

public record ChargesSimulation(
        BigDecimal revenueBase,       // CA pris en compte (encaissé par défaut)
        BigDecimal urssafRate,        // taux URSSAF appliqué
        BigDecimal urssafAmount,      // cotisations sociales
        BigDecimal incomeTaxRate,     // versement libératoire (ou 0)
        BigDecimal incomeTaxAmount,   // impôt estimé
        BigDecimal cfeProvision,      // provision indicative
        BigDecimal totalProvision,    // somme à mettre de côté
        BigDecimal netAfterCharges    // revenueBase - totalProvision
) {
}
