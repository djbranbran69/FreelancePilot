package com.freelancepilot.domain.port.in;

import com.freelancepilot.domain.model.ChargesSimulation;

import java.math.BigDecimal;
import java.util.UUID;

public interface ChargesSimulationUseCase {
    /**
     * Simule charges et impôt pour l'utilisateur, sur la base de son CA encaissé
     * par défaut, ou sur un montant explicite fourni.
     */
    ChargesSimulation simulate(UUID userId, BigDecimal customRevenueBase);
}
