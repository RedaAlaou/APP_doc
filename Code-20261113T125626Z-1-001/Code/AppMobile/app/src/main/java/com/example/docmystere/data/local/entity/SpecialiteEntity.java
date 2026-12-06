package com.example.docmystere.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "specialite",
        foreignKeys = @ForeignKey(
                entity        = BrancheEntity.class,
                parentColumns = "id",
                childColumns  = "brancheId",
                onDelete      = ForeignKey.CASCADE
        ),
        indices = { @Index("brancheId") }
)
public class SpecialiteEntity {

    @PrimaryKey
    public int    id;
    public int    brancheId;
    public String nom;
    public String icone;
    public String description;
    public float  scoreFinal = 20f; // ✅ score max de la spécialité (défaut 20)

    public SpecialiteEntity() {}
}