package com.example.docmystere.model;

import com.example.docmystere.model.CartePathologie;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PhaseQuestion;
import com.example.docmystere.model.modes.ModeJeu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Singleton PartieEnCours — état complet de la partie en mémoire.
 * Jamais stocké en base de données.
 * Réinitialisé à chaque nouvelle partie via reset().
 */
public class PartieEnCours {

    private static PartieEnCours instance;

    // Configuration
    private ModeJeu         modeJeu;
    private CartePathologie carte;
    private CartePathologie carteMauvaisDoc; // carte différentielle pour le Mauvais Docteur
    private int             niveauDifficulte;
    private int             tour = 0;

    // Joueurs
    private List<Joueur> joueurs = new ArrayList<>();

    // Phases de la partie
    private List<PhaseQuestion> phases     = new ArrayList<>();
    private int                 phaseIndex = 0;

    // État
    private Joueur joueurElimine;
    private String resultatVictoire;

    // ===================================================
    // SINGLETON
    // ===================================================
    private PartieEnCours() {}

    public static PartieEnCours getInstance() {
        if (instance == null) instance = new PartieEnCours();
        return instance;
    }

    // ===================================================
    // ATTRIBUTION DES RÔLES
    // Mélange les joueurs aléatoirement puis attribue :
    //   ModeMystere            → 1 Imposteur + reste Bons Docteurs
    //   ModeMystereEtMauvaisDoc → 1 Imposteur + 1 Mauvais Docteur + reste Bons Docteurs
    // ===================================================
    public void attribuerRoles() {
        // Premier shuffle — pour assigner les rôles aléatoirement
        Collections.shuffle(joueurs);

        String modeNom = modeJeu != null
                ? modeJeu.getClass().getSimpleName()
                : "ModeMystere";

        if ("ModeMystereEtMauvaisDoc".equals(modeNom)) {
            joueurs.get(0).setRole(new Role(1, Role.DOC_MYSTERE, false, 1));
            joueurs.get(1).setRole(new Role(2, Role.MAUVAIS_DOC, true, 1));
            for (int i = 2; i < joueurs.size(); i++) {
                joueurs.get(i).setRole(
                        new Role(3, Role.MEDECIN, true, joueurs.size() - 2)
                );
            }
        } else {
            joueurs.get(0).setRole(new Role(1, Role.DOC_MYSTERE, false, 1));
            for (int i = 1; i < joueurs.size(); i++) {
                joueurs.get(i).setRole(
                        new Role(3, Role.MEDECIN, true, joueurs.size() - 1)
                );
            }
        }

        // Deuxième shuffle — pour mélanger l'ordre d'affichage
        // ainsi l'imposteur n'est pas toujours le premier à voir son rôle
        Collections.shuffle(joueurs);
    }

    // ===================================================
    // DÉMARRER
    // ===================================================
    public void demarrer() {
        if (modeJeu != null) modeJeu.demarrer(this);
    }

    // ===================================================
    // PHASES
    // ===================================================
    public PhaseQuestion getPhaseCourante() {
        if (phaseIndex < phases.size()) return phases.get(phaseIndex);
        return null;
    }

    public boolean hasNextPhase() {
        return phaseIndex < phases.size() - 1;
    }

    public void passerTourSuivant() { phaseIndex++; }

    public boolean isPhaseTerminee() { return phaseIndex >= phases.size(); }

    // ===================================================
    // VOTE
    // ===================================================
    public Joueur eliminerParVote(List<Joueur> candidats) {
        if (candidats == null || candidats.isEmpty()) return null;
        List<Joueur> tries = new ArrayList<>(candidats);
        tries.sort((a, b) -> a.getNom().compareToIgnoreCase(b.getNom()));
        Joueur elimine = tries.get(0);
        elimine.setElimine(true);
        this.joueurElimine = elimine;
        return elimine;
    }

    // ===================================================
    // VICTOIRE
    // ===================================================
    public boolean verifierVictoire() {
        if (modeJeu != null) return modeJeu.verifierVictoire(this);
        return false;
    }

    // ===================================================
    // JOUEURS ACTIFS
    // ===================================================
    public List<Joueur> getJoueursActifs() {
        List<Joueur> actifs = new ArrayList<>();
        for (Joueur j : joueurs) if (j.isActif()) actifs.add(j);
        return actifs;
    }

    // ===================================================
    // CLASSEMENT
    // ===================================================
    public List<Joueur> getClassement() {
        List<Joueur> classement = new ArrayList<>(joueurs);
        classement.sort((a, b) -> b.getScore() - a.getScore());
        return classement;
    }

    // ===================================================
    // RÉINITIALISER
    // ===================================================
    public void reset() {
        modeJeu          = null;
        carte            = null;
        carteMauvaisDoc  = null;
        niveauDifficulte = 1;
        tour             = 0;
        joueurs          = new ArrayList<>();
        phases           = new ArrayList<>();
        phaseIndex       = 0;
        joueurElimine    = null;
        resultatVictoire = null;
    }

    // ===================================================
    // GETTERS / SETTERS
    // ===================================================
    public ModeJeu             getModeJeu()          { return modeJeu; }
    public CartePathologie     getCarte()            { return carte; }
    public CartePathologie     getCarteMauvaisDoc()  { return carteMauvaisDoc; }
    public int                 getNiveauDifficulte() { return niveauDifficulte; }
    public int                 getTour()             { return tour; }
    public List<Joueur>        getJoueurs()          { return joueurs; }
    public List<PhaseQuestion> getPhases()           { return phases; }
    public int                 getPhaseIndex()       { return phaseIndex; }
    public Joueur              getJoueurElimine()    { return joueurElimine; }
    public String              getResultatVictoire() { return resultatVictoire; }

    public void setModeJeu(ModeJeu m)              { this.modeJeu = m; }
    public void setCarte(CartePathologie c)         { this.carte = c; }
    public void setCarteMauvaisDoc(CartePathologie c) { this.carteMauvaisDoc = c; }
    public void setNiveauDifficulte(int n)          { this.niveauDifficulte = n; }
    public void setTour(int tour)                   { this.tour = tour; }
    public void setJoueurs(List<Joueur> j)          { this.joueurs = j; }
    public void setPhases(List<PhaseQuestion> p)    { this.phases = p; phaseIndex = 0; }
    public void setResultatVictoire(String r)       { this.resultatVictoire = r; }
}