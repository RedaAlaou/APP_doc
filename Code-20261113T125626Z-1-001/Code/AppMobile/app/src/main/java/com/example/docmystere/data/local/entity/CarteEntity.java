package com.example.docmystere.data.local.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entité Room — Carte pathologie.
 * Pas de foreign key pour éviter les erreurs d'ordre de sync.
 * La relation avec SpecialiteEntity est gérée via le champ specialiteId.
 * Synchronisée depuis GET /api/cartes
 * Contient tous les champs enrichis du back-office.
 */
@Entity(
        tableName = "carte",
        indices = { @Index("specialiteId") }
)
public class CarteEntity {

    @PrimaryKey
    public int    id;

    /** ID de la spécialité associée */
    public int    specialiteId;

    /** Nom de la spécialité — dénormalisé pour éviter un JOIN */
    public String specialiteNom;

    public String nom;
    public String categorie;
    public String appareil;
    public String localisation;
    public String fonction;
    public String contexte;
    public String definition;
    public String signesCliniques;
    public String pieges;
    public String resume;

    public CarteEntity() {}
}