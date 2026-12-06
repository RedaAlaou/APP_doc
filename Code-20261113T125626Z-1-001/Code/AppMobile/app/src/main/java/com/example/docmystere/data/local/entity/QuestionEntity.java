package com.example.docmystere.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "question",
        foreignKeys = @ForeignKey(
                entity        = CarteEntity.class,
                parentColumns = "id",
                childColumns  = "carteId",
                onDelete      = ForeignKey.CASCADE
        ),
        indices = { @Index("carteId") }
)
public class QuestionEntity {

    @PrimaryKey
    public int    id;
    public int    carteId;
    public String enonce;
    public String imagePath; // ✅ image JPEG optionnelle

    public QuestionEntity() {}
}