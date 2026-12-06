package com.example.docmystere.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.LiveData;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.entity.CarteEntity;
import com.example.docmystere.data.local.entity.DifferentielEntity;
import com.example.docmystere.model.CartePathologie;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.PhaseQuestion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * ViewModel principal du jeu.
 * Gère l'attribution des rôles, la phase de questions,
 * les votes, les scores et la révélation.
 */
public class JeuViewModel extends AndroidViewModel {

    // Phase courante
    private final MutableLiveData<PhaseQuestion> _phaseCourante = new MutableLiveData<>();
    public final LiveData<PhaseQuestion> phaseCourante = _phaseCourante;

    // Phase terminée → passer au vote
    private final MutableLiveData<Boolean> _phaseTerminee = new MutableLiveData<>(false);
    public final LiveData<Boolean> phaseTerminee = _phaseTerminee;

    // Joueur éliminé après le vote
    private final MutableLiveData<Joueur> _joueurElimine = new MutableLiveData<>();
    public final LiveData<Joueur> joueurElimine = _joueurElimine;

    // Résultat de la partie
    private final MutableLiveData<String> _resultat = new MutableLiveData<>();
    public final LiveData<String> resultat = _resultat;

    // Rôles attribués et prêts à afficher
    private final MutableLiveData<Boolean> _rolesAttribues = new MutableLiveData<>(false);
    public final LiveData<Boolean> rolesAttribues = _rolesAttribues;

    // Attribution terminée → passer à la phase suivante
    private final MutableLiveData<Boolean> _attributionTerminee = new MutableLiveData<>(false);
    public final LiveData<Boolean> attributionTerminee = _attributionTerminee;

    private int indexAttributionCourant = 0;

    public JeuViewModel(Application application) {
        super(application);
    }

    // ===================================================
    // ATTRIBUTION DES RÔLES
    // 1. Attribue les rôles (mélange + assignation)
    // 2. Mélange les différentiels et charge celui du Mauvais Docteur
    // 3. Notifie l'UI via _rolesAttribues
    // ===================================================
    public void attribuerRolesEtDemarrer() {
        // Nouvelle partie / nouvelle manche : oublier l'état de la précédente
        _rolesAttribues.setValue(false);
        _attributionTerminee.setValue(false);
        _phaseTerminee.setValue(false);
        PartieEnCours.getInstance().setCarteMauvaisDoc(null);

        AppDatabase.dbExecutor.execute(() -> {
            PartieEnCours partie = PartieEnCours.getInstance();

            // Étape 1 : mélanger et attribuer les rôles
            partie.attribuerRoles();

            // Étape 2 : charger le différentiel pour le Mauvais Docteur
            String modeNom = partie.getModeJeu() != null
                    ? partie.getModeJeu().getClass().getSimpleName()
                    : "ModeMystere";

            if ("ModeMystereEtMauvaisDoc".equals(modeNom) && partie.getCarte() != null) {
                int carteId = partie.getCarte().getId();

                List<DifferentielEntity> differentiels = AppDatabase
                        .getInstance(getApplication())
                        .differentielDao()
                        .getByCarteId(carteId);

                if (differentiels != null && !differentiels.isEmpty()) {
                    Collections.shuffle(differentiels);
                    int differentielCarteId = differentiels.get(0).differentielId;

                    CarteEntity carteDiff = AppDatabase
                            .getInstance(getApplication())
                            .carteDao()
                            .getById(differentielCarteId);

                    if (carteDiff != null) {
                        partie.setCarteMauvaisDoc(
                                CartePathologie.fromEntity(carteDiff)
                        );
                    }
                }
            }

            // Étape 3 : notifier l'UI que les rôles sont prêts
            _rolesAttribues.postValue(true);
        });
    }

    // ===================================================
    // NAVIGATION ATTRIBUTION — joueur par joueur
    // ===================================================

    /** Réinitialise l'index d'attribution */
    public void demarrerAttribution() {
        indexAttributionCourant = 0;
    }

    /** Retourne le joueur courant pendant l'attribution */
    public Joueur getJoueurAttributionCourant() {
        List<Joueur> joueurs = PartieEnCours.getInstance().getJoueurs();
        if (indexAttributionCourant < joueurs.size())
            return joueurs.get(indexAttributionCourant);
        return null;
    }

    /** Passe au joueur suivant — notifie si attribution terminée */
    public void joueurSuivantAttribution() {
        indexAttributionCourant++;
        if (indexAttributionCourant >= PartieEnCours.getInstance().getJoueurs().size()) {
            _attributionTerminee.setValue(true);
        }
    }

    public int getIndexAttributionCourant() { return indexAttributionCourant; }
    public int getNbJoueurs()               { return PartieEnCours.getInstance().getJoueurs().size(); }

    // ===================================================
    // PHASE DE QUESTIONS
    // ===================================================

    /** Charge la première phase depuis PartieEnCours */
    public void chargerPremierPhase() {
        PartieEnCours partie = PartieEnCours.getInstance();
        PhaseQuestion phase  = partie.getPhaseCourante();
        _phaseCourante.postValue(phase);
    }

    /** Passe à la phase suivante ou notifie la fin */
    public void phaseSuivante() {
        PartieEnCours partie = PartieEnCours.getInstance();
        if (partie.hasNextPhase()) {
            partie.passerTourSuivant();
            _phaseCourante.setValue(partie.getPhaseCourante());
        } else {
            _phaseTerminee.setValue(true);
        }
    }

    public int getNumeroPhaseCourant() {
        return PartieEnCours.getInstance().getPhaseIndex() + 1;
    }

    public int getTotalPhases() {
        return PartieEnCours.getInstance().getPhases().size();
    }

    // ===================================================
    // VOTE
    // ===================================================

    /** Retourne les joueurs encore actifs */
    public List<Joueur> getJoueursActifs() {
        return PartieEnCours.getInstance().getJoueursActifs();
    }

    /** Élimine directement un joueur (usage interne) */
    public Joueur eliminerJoueur(Joueur joueur) {
        List<Joueur> candidats = new ArrayList<>();
        candidats.add(joueur);
        Joueur elimine = PartieEnCours.getInstance().eliminerParVote(candidats);
        _joueurElimine.setValue(elimine);
        return elimine;
    }

    /**
     * Compte les votes et élimine le joueur le plus voté.
     * En cas d'égalité → ordre alphabétique.
     */
    public Joueur compterVotesEtEliminer(Map<Joueur, Integer> voteCounts) {
        int maxVotes = 0;
        for (int count : voteCounts.values()) {
            if (count > maxVotes) maxVotes = count;
        }

        List<Joueur> candidats = new ArrayList<>();
        for (Map.Entry<Joueur, Integer> entry : voteCounts.entrySet()) {
            if (entry.getValue() == maxVotes) {
                candidats.add(entry.getKey());
            }
        }

        candidats.sort((a, b) -> a.getNom().compareToIgnoreCase(b.getNom()));
        return eliminerJoueur(candidats.get(0));
    }

    // ===================================================
    // SCORES
    // ===================================================

    /**
     * Calcule et attribue les scores après chaque vote.
     *
     * Règles :
     *   - Bon Médecin qui a voté pour l'imposteur/mauvais doc éliminé → +5
     *   - Bon Médecin qui a voté pour un bon médecin → +0
     *   - Imposteur/Mauvais Doc qui survivent ce tour → +5
     *     (appelé APRÈS élimination, l'éliminé n'est plus dans getJoueursActifs())
     *
     * @param votesIndividuels Map voteur → candidat choisi
     * @param elimine          le joueur éliminé ce tour
     */
    public void calculerScores(Map<Joueur, Joueur> votesIndividuels, Joueur elimine) {
        boolean elimineCibleValide = elimine.isDocMystere() || elimine.isMauvaisDoc();

        // +5 aux Bons Médecins qui ont bien voté
        for (Map.Entry<Joueur, Joueur> entry : votesIndividuels.entrySet()) {
            Joueur voteur = entry.getKey();
            Joueur cible  = entry.getValue();

            if (voteur.isMedecin() && cible.equals(elimine) && elimineCibleValide) {
                voteur.addScore(5);
            }
        }

        // +5 aux imposteurs/mauvais doc qui survivent ce tour
        // (l'éliminé n'est plus dans getJoueursActifs())
        for (Joueur j : PartieEnCours.getInstance().getJoueursActifs()) {
            if (j.isDocMystere() || j.isMauvaisDoc()) {
                j.addScore(5);
            }
        }
    }

    // ===================================================
    // VICTOIRE
    // ===================================================

    /** Vérifie si la partie est terminée */
    public boolean verifierVictoire() {
        return PartieEnCours.getInstance().verifierVictoire();
    }

    /** Vérifie si le Doc Mystère a été éliminé */
    public boolean estDocMystereElimine() {
        Joueur elimine = PartieEnCours.getInstance().getJoueurElimine();
        return elimine != null && elimine.isDocMystere();
    }

    // ===================================================
    // CLASSEMENT
    // ===================================================

    /** Retourne les joueurs triés par score décroissant */
    public List<Joueur> getClassement() {
        return PartieEnCours.getInstance().getClassement();
    }

    /** Retourne la carte médicale de la partie */
    public CartePathologie getCarte() {
        return PartieEnCours.getInstance().getCarte();
    }
}