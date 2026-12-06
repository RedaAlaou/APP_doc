package com.example.docmystere.model.modes;

import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.RegleJeu;

/**
 * Mode de jeu QCM — Questions à Choix Multiples.
 *
 * Mode solo : 1 seul joueur, pas de rôles, pas d'élimination.
 * La logique du jeu est entièrement gérée par QCMViewModel
 * et QuestionQCMFragment (feedback immédiat, score, timer niveau 3).
 *
 * Les méthodes demarrer() et verifierVictoire() héritées de ModeJeu
 * ne sont pas utilisées — le flow QCM est indépendant du système
 * de phases et de votes des modes multijoueurs.
 */
public class ModeQCM extends ModeJeu {

    /**
     * Constructeur — initialise le mode avec son nom et sa règle.
     * Règle : exactement 1 joueur (mode solo).
     */
    public ModeQCM() {
        super(
                "QCM",
                new RegleJeu("Mode solo — Questions à choix multiples.", 1, 1)
        );
    }

    /**
     * Non applicable au mode QCM.
     * Le démarrage est géré par QCMViewModel.charger(specialiteId, niveau).
     */
    @Override
    public void demarrer(PartieEnCours partie) {
        // Mode solo — aucune phase multijoueur à initialiser
    }

    /**
     * Non applicable au mode QCM.
     * Pas de condition de victoire — le score est affiché dans ScoreQCMFragment.
     *
     * @return false toujours (non utilisé)
     */
    @Override
    public boolean verifierVictoire(PartieEnCours partie) {
        return false;
    }
}