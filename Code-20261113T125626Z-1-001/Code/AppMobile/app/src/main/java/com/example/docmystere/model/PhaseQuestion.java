package com.example.docmystere.model;

import com.example.docmystere.model.Joueur;

/**
 * Une phase de question = une paire poseur → cible.
 * Générée par ModeJeu.demarrer() pour toute la partie.
 */
public class PhaseQuestion {

    private Joueur poseur;        // qui pose la question
    private Joueur cible;         // à qui la question est posée
    private int    numeroQuestion;
    private int    totalQuestions;
    private boolean estBonus;     // true = phase bonus après élimination

    public PhaseQuestion(Joueur poseur, Joueur cible,
                         int numeroQuestion, int totalQuestions,
                         boolean estBonus) {
        this.poseur          = poseur;
        this.cible           = cible;
        this.numeroQuestion  = numeroQuestion;
        this.totalQuestions  = totalQuestions;
        this.estBonus        = estBonus;
    }

    public Joueur getPoseur()         { return poseur; }
    public Joueur getCible()          { return cible; }
    public int    getNumeroQuestion() { return numeroQuestion; }
    public int    getTotalQuestions() { return totalQuestions; }
    public boolean isEstBonus()       { return estBonus; }
}
