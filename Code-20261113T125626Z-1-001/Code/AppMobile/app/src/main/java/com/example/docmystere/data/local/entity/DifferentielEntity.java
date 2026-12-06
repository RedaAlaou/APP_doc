package com.example.docmystere.data.local.entity;

import androidx.room.Entity;

/**
 * Entité Room — Lien différentiel entre deux cartes.
 * Pas de foreign key pour éviter les erreurs d'ordre de sync.
 * La relation avec CarteEntity est gérée via le champ carteId.
 * Synchronisée depuis GET /api/differentiels
 */
@Entity(
        tableName = "differentiel",
        primaryKeys = {"carteId", "differentielId"}
)
public class DifferentielEntity {

    /** ID de la carte principale */
    public int carteId;

    /** ID de la carte utilisée comme différentiel */
    public int differentielId;

    public DifferentielEntity() {}

    public DifferentielEntity(int carteId, int differentielId) {
        this.carteId = carteId;
        this.differentielId = differentielId;
    }
}