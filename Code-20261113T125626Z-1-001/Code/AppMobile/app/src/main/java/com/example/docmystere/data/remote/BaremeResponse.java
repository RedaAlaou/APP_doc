package com.example.docmystere.data.remote;

/**
 * Réponse API — Barème d'une spécialité.
 * Désérialisée depuis GET /api/bareme?specialiteId=X
 */
public class BaremeResponse {

    public int   id;
    public int   specialiteId;
    public int   nbBonnesReponses;       // 0, 1, 2, 3...
    public float pointsBonneReponse;     // ex: 1.0
    public float pointsMauvaiseReponse;  // ex: -0.5  (valeur négative)
    public float pointsBonneNonCochee;   // ex: -0.25 (valeur négative)
}