package com.example.docmystere.model;

/**
 * Règles de jeu associées à un mode.
 * Définit les contraintes (min/max joueurs, description).
 */
public class RegleJeu {

    private String description;
    private int    minJoueurs;
    private int    maxJoueurs;

    public RegleJeu(String description, int minJoueurs, int maxJoueurs) {
        this.description = description;
        this.minJoueurs  = minJoueurs;
        this.maxJoueurs  = maxJoueurs;
    }

    public String getDescription() { return description; }
    public int    getMinJoueurs()  { return minJoueurs; }
    public int    getMaxJoueurs()  { return maxJoueurs; }

    public boolean validerNbJoueurs(int nb) {
        return nb >= minJoueurs && nb <= maxJoueurs;
    }
}
