package com.example.docmystere.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "bareme")
public class BaremeEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int   specialiteId;
    public int   nbBonnesReponses;       // 0, 1, 2, 3...
    public float pointsBonneReponse;     // ex: 1.0
    public float pointsMauvaiseReponse;  // ex: -0.5
    public float pointsBonneNonCochee;   // ex: -0.25

    public BaremeEntity() {}
}