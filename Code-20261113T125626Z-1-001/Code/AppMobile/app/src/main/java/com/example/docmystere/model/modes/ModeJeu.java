package com.example.docmystere.model.modes;


import com.example.docmystere.model.ConfigurationPartie;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.PhaseQuestion;
import com.example.docmystere.model.RegleJeu;
import com.example.docmystere.model.Role;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe abstraite ModeJeu.
 * Chaque mode de jeu hérite de cette classe et implémente
 * demarrer() et verifierVictoire().
 *
 * Logique commune :
 *   - générerPhases() → crée les paires poseur/cible
 *   - attribuerRoles() → distribue les rôles aux joueurs
 *   - eliminerJoueur() → vote + règle égalité alphabétique
 */
public abstract class ModeJeu implements ConfigurationPartie {

    protected String   nom;
    protected RegleJeu regleJeu;

    public ModeJeu(String nom, RegleJeu regleJeu) {
        this.nom      = nom;
        this.regleJeu = regleJeu;
    }

    public String   getNom()      { return nom; }
    public RegleJeu getRegleJeu() { return regleJeu; }

    // ===================================================
    // MÉTHODES ABSTRAITES — chaque mode les implémente
    // ===================================================
    public abstract void demarrer(PartieEnCours partie);
    public abstract boolean verifierVictoire(PartieEnCours partie);

    // ===================================================
    // GÉNÉRATION DES PHASES DE QUESTIONS
    // Chaque joueur actif pose une question à un autre
    // ===================================================
    protected List<PhaseQuestion> genererPhases(List<Joueur> joueurs, boolean estBonus) {
        List<PhaseQuestion> phases = new ArrayList<>();
        List<Joueur> actifs = new ArrayList<>();
        for (Joueur j : joueurs) {
            if (j.isActif()) actifs.add(j);
        }

        int total = actifs.size();
        for (int i = 0; i < total; i++) {
            Joueur poseur = actifs.get(i);
            Joueur cible  = actifs.get((i + 1) % total); // rotation circulaire
            phases.add(new PhaseQuestion(poseur, cible, i + 1, total, estBonus));
        }
        return phases;
    }

    // ===================================================
    // ÉLIMINATION — règle d'égalité alphabétique
    // Si plusieurs joueurs ont le même nombre de votes
    // → éliminer celui dont le nom vient en premier alphabétiquement
    // ===================================================
    protected Joueur choisirElimine(List<Joueur> joueursActifs,
                                    List<Joueur> candidats) {
        if (candidats.size() == 1) return candidats.get(0);

        // Trier par ordre alphabétique du nom
        List<Joueur> tries = new ArrayList<>(candidats);
        Collections.sort(tries, (a, b) ->
                a.getNom().compareToIgnoreCase(b.getNom())
        );
        return tries.get(0); // Le premier alphabétiquement
    }

    // ===================================================
    // ATTRIBUTION DES RÔLES — mélange aléatoire
    // ===================================================
    protected void attribuerRoles(List<Joueur> joueurs, List<Role> roles) {
        // Construire la liste des rôles selon le nombre de joueurs
        List<Role> listeRoles = new ArrayList<>();
        for (Role r : roles) {
            for (int i = 0; i < r.getNombre(); i++) {
                listeRoles.add(r);
            }
        }
        // Compléter avec des rôles Médecin si nécessaire
        // (déjà géré dans les sous-classes)

        // Mélanger les rôles
        Collections.shuffle(listeRoles);

        // Attribuer un rôle à chaque joueur
        for (int i = 0; i < joueurs.size(); i++) {
            if (i < listeRoles.size()) {
                joueurs.get(i).setRole(listeRoles.get(i));
            }
        }
    }
    /**
     * Régénère les phases de questions pour les joueurs encore actifs.
     * NE réassigne PAS les rôles — utilisé pour continuer le jeu
     * après une élimination.
     */
    public void regenererPhases(PartieEnCours partie) {
        List<Joueur> actifs = partie.getJoueursActifs();
        partie.setPhases(genererPhases(actifs, true));
    }

    @Override
    public boolean valider() {
        PartieEnCours partie = PartieEnCours.getInstance();
        return regleJeu.validerNbJoueurs(partie.getJoueurs().size());
    }
}
