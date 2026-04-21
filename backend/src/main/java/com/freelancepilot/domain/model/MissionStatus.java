package com.freelancepilot.domain.model;

public enum MissionStatus {
    DRAFT,       // prévisionnel, pas encore signé
    IN_PROGRESS, // en cours, jours consommés
    INVOICED,    // facturée, en attente de paiement
    PAID,        // encaissée
    CANCELLED    // annulée / perdue
}
