package com.freelancepilot.domain.model;

/**
 * Catégories d'activité au sens micro-entrepreneur.
 * Détermine les taux URSSAF et le seuil de chiffre d'affaires.
 */
public enum ActivityCategory {
    BIC_SERVICES,   // prestations commerciales / BIC — seuil 77 700€
    BNC_LIBERAL,    // prestations libérales / BNC — seuil 77 700€
    BIC_VENTE       // ventes de marchandises — seuil 188 700€
}
