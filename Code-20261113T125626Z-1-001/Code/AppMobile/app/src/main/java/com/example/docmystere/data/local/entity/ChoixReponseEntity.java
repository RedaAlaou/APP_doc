package com.example.docmystere.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.example.docmystere.data.local.entity.QuestionEntity;

/**
 * Entité Room — Choix de réponse QCM.
 * Synchronisée depuis l'API avec les questions.
 */
@Entity(
        tableName = "choix_reponse",
        foreignKeys = @ForeignKey(
                entity        = QuestionEntity.class,
                parentColumns = "id",
                childColumns  = "questionId",
                onDelete      = ForeignKey.CASCADE
        ),
        indices = { @Index("questionId") }
)
public class ChoixReponseEntity {

    @PrimaryKey
    public int     id;
    public int     questionId;
    public String  texte;
    public boolean bonneReponse;

    public ChoixReponseEntity() {}
}
