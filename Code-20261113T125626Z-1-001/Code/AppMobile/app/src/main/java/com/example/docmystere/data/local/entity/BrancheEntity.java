package com.example.docmystere.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entité Room — Branche médicale.
 * Synchronisée depuis GET /api/branches
 */
@Entity(tableName = "branche")
public class BrancheEntity {

    @PrimaryKey
    public int    id;
    public String nom;
    public String icone;

    public BrancheEntity() {}

    public BrancheEntity(int id, String nom, String icone) {
        this.id    = id;
        this.nom   = nom;
        this.icone = icone;
    }
}
