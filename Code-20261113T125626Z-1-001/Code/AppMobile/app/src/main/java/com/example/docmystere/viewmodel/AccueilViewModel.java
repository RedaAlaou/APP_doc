package com.example.docmystere.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.entity.SpecialiteEntity;
import com.example.docmystere.data.local.entity.BrancheEntity;
import com.example.docmystere.data.repository.BaremeRepository;
import com.example.docmystere.data.repository.BrancheRepository;
import com.example.docmystere.data.repository.DifferentielRepository;
import com.example.docmystere.data.repository.SpecialiteRepository;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.modes.ModeDefiTournant;
import com.example.docmystere.model.modes.ModeDiagnosticSolo;
import com.example.docmystere.model.modes.ModeMystere;
import com.example.docmystere.model.modes.ModeMystereEtMauvaisDoc;
import com.example.docmystere.model.modes.ModeQCM;

import java.util.List;

/**
 * ViewModel de l'écran d'accueil.
 *
 * Responsabilités :
 *  - Exposer la liste des branches (LiveData Room)
 *  - Déclencher la synchronisation complète au démarrage
 *  - Enregistrer le mode de jeu choisi dans PartieEnCours
 *
 * Sync au démarrage (séquentielle pour éviter les violations FK) :
 *   Branches → Spécialités → Barèmes (par spécialité) + Différentiels (parallèle)
 *
 * Offline-First : Room sert les données en cache si le serveur est indisponible.
 */
public class AccueilViewModel extends AndroidViewModel {

    // -------------------------------------------------------
    // Dépendances
    // -------------------------------------------------------

    /** Repository des branches — gère Room + sync réseau */
    private final BrancheRepository brancheRepository;

    // -------------------------------------------------------
    // LiveData exposée
    // -------------------------------------------------------

    /** Liste des branches observée par AccueilFragment */
    public final LiveData<List<BrancheEntity>> branches;

    // -------------------------------------------------------
    // Constructeur
    // -------------------------------------------------------

    public AccueilViewModel(Application application) {
        super(application);
        brancheRepository = new BrancheRepository(application);

        // Observation Room — données servies même hors ligne
        branches = brancheRepository.getBranches();

        // Sync complète au démarrage — une seule fois
        syncToutesLesDonnees(application);
    }

    // -------------------------------------------------------
    // Synchronisation
    // -------------------------------------------------------

    /**
     * Sync séquentielle pour respecter les contraintes FK de Room :
     *
     * 1. Branches en premier   → FK parent des spécialités
     * 2. Spécialités dans le callback des branches
     * 3. Barèmes dans le callback des spécialités
     *    → sync par spécialité depuis Room (toutes les spécialités disponibles)
     * 4. Différentiels en parallèle (pas de FK sur branches/spécialités)
     *
     * Sans cette séquence → SQLiteConstraintException FOREIGN KEY.
     */
    private void syncToutesLesDonnees(Application application) {

        SpecialiteRepository specialiteRepo = new SpecialiteRepository(application);
        BaremeRepository     baremeRepo     = new BaremeRepository(application);

        // ✅ Branches → Spécialités → Barèmes (chaîne de callbacks)
        brancheRepository.syncBranches(() -> {

            // Spécialités syncées après les branches (respect FK)
            specialiteRepo.syncAll();

            // ✅ Barèmes syncés après les spécialités
            // On lit toutes les spécialités depuis Room puis on sync
            // le barème de chacune depuis le serveur
            AppDatabase.dbExecutor.execute(() -> {
                try {
                    List<SpecialiteEntity> specialites =
                            AppDatabase.getInstance(application)
                                    .specialiteDao()
                                    .getAllSync(); // lecture synchrone
                    for (SpecialiteEntity sp : specialites) {
                        baremeRepo.syncBySpecialite(sp.id, null);
                    }
                } catch (Exception e) {
                    // Serveur indisponible → barèmes locaux utilisés
                }
            });
        });

        // Différentiels indépendants — peuvent tourner en parallèle
        new DifferentielRepository(application).syncAll();
    }

    // -------------------------------------------------------
    // Choix du mode de jeu
    // -------------------------------------------------------

    /**
     * Instancie le mode de jeu choisi et l'enregistre dans PartieEnCours (Singleton).
     * Appelé depuis AccueilFragment au clic sur un bouton de mode.
     *
     * Modes disponibles :
     *  - ModeMystere            → Mystère Diagnostique (multijoueur, rôles cachés)
     *  - ModeMystereEtMauvaisDoc → Mystère + Mauvais Médecin
     *  - ModeDiagnosticSolo     → Résolution de cas en individuel
     *  - ModeDefiTournant       → Tournoi en groupes
     *  - ModeQCM                → Questions à choix multiples (solo)
     *
     * @param nomMode Nom de la classe du mode (ex: "ModeMystere")
     */
    public void choisirMode(String nomMode) {
        PartieEnCours partie = PartieEnCours.getInstance();
        switch (nomMode) {
            case "ModeMystere":
                partie.setModeJeu(new ModeMystere());
                break;
            case "ModeMystereEtMauvaisDoc":
                partie.setModeJeu(new ModeMystereEtMauvaisDoc());
                break;
            case "ModeDiagnosticSolo":
                partie.setModeJeu(new ModeDiagnosticSolo());
                break;
            case "ModeDefiTournant":
                partie.setModeJeu(new ModeDefiTournant());
                break;
            case "ModeQCM":
                partie.setModeJeu(new ModeQCM());
                break;
        }
    }

    // -------------------------------------------------------
    // Accesseur
    // -------------------------------------------------------

    /**
     * Retourne le nom simple de la classe du mode actuellement choisi.
     * Retourne "ModeMystere" par défaut si aucun mode n'est défini.
     *
     * @return Nom du mode (ex: "ModeQCM", "ModeMystere")
     */
    public String getModeChoisi() {
        if (PartieEnCours.getInstance().getModeJeu() == null) return "ModeMystere";
        return PartieEnCours.getInstance().getModeJeu().getClass().getSimpleName();
    }
}