package com.example.docmystere.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Une partie terminée, enregistrée automatiquement pour les tests de thèse.
 * Une ligne = une partie (= une manche). Exportable en CSV.
 *
 * Les listes de joueurs et de scores sont stockées sous forme de texte
 * séparé par « | », dans le même ordre (joueur i ↔ score i).
 * Si l'anonymisation est active au moment de la partie, les noms sont
 * remplacés par les pseudos J1, J2… de la session.
 */
@Entity(tableName = "partie_historique")
public class PartieHistoriqueEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long    sessionId;
    public int     numeroManche;
    public long    dateDebut;       // epoch ms
    public long    dureeSecondes;
    public String  chapitre;        // spécialité / chapitre joué
    public String  diagnostic;      // carte du Mystère
    public String  mode;            // « Mystère » ou « Mystère & Mauvais Docteur »
    public int     nbJoueurs;
    public String  joueurs;         // « Ana | Bilal | J3 »
    public String  scores;          // « 12 | 9 | 7 »
    public String  gagnant;         // meilleur score (ex æquo séparés par « / »)
    public String  campGagnant;     // Bons Docteurs, Doc Mystère…
    public boolean anonymise;
}
