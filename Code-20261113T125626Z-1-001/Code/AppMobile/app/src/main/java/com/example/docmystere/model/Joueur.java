package com.example.docmystere.model;

import com.example.docmystere.model.Avatar;
import com.example.docmystere.model.Role;

/**
 * Joueur participant à une partie.
 * Créé pendant la phase de configuration — jamais stocké en base.
 * Associé à un Avatar et un Role.
 */
public class Joueur {

    private String  nom;
    private Avatar avatar;
    private Role role;
    private boolean elimine;
    private int     score;

    public Joueur(String nom, Avatar avatar) {
        this.nom     = nom;
        this.avatar  = avatar;
        this.elimine = false;
        this.score   = 0;
    }

    // ===== GETTERS =====
    public String  getNom()     { return nom; }
    public Avatar  getAvatar()  { return avatar; }
    public Role    getRole()    { return role; }
    public boolean isElimine()  { return elimine; }
    public int     getScore()   { return score; }

    // ===== SETTERS =====
    public void setRole(Role role)      { this.role = role; }
    public void setElimine(boolean e)   { this.elimine = e; }
    public void setScore(int score)     { this.score = score; }

    // Ajouter des points
    public void addScore(int points) { this.score += points; }

    // Vérifier si le joueur est encore actif
    public boolean isActif() { return !elimine; }

    // Vérifier si c'est le Doc Mystère
    public boolean isDocMystere() {
        return role != null && role.isDocMystere();
    }

    // Vérifier si c'est le Mauvais Docteur
    public boolean isMauvaisDoc() {
        return role != null && role.isMauvaisDoc();
    }

    // Vérifier si c'est un Bon Médecin
    public boolean isMedecin() {
        return role != null && role.isMedecin();
    }

    @Override
    public String toString() { return nom; }
}
