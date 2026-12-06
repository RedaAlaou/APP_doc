package com.example.docmystere.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.entity.SpecialiteEntity;
import com.example.docmystere.data.remote.ApiService;
import com.example.docmystere.data.remote.DifferentielResponse;
import com.example.docmystere.data.remote.QuestionResponse;
import com.example.docmystere.data.remote.RetrofitClient;
import com.example.docmystere.data.repository.SpecialiteRepository;
import com.example.docmystere.model.PartieEnCours;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ViewModel partagé entre ChoixBrancheFragment et ChoixSpecialiteFragment.
 *
 * Responsabilités :
 *  - Charger et exposer la liste des spécialités d'une branche
 *  - Vérifier si une spécialité est opérationnelle (mode normal ou mode QCM)
 *
 * Stratégie Room-First (modes normal ET QCM) :
 *  1. Room contient les données → réponse immédiate (0 ms, offline OK)
 *  2. Room insuffisant + sync déjà fait → non opérationnelle immédiatement
 *  3. Room entièrement vide (première installation) → vérifier via API
 */
public class ConfigurationViewModel extends AndroidViewModel {

    // -------------------------------------------------------
    // Dépendances
    // -------------------------------------------------------

    /** Repository des spécialités (Room + sync réseau) */
    private final SpecialiteRepository specialiteRepository;

    /** Accès direct à la base Room pour les vérifications rapides */
    private final AppDatabase db;

    /** Service Retrofit pour les appels API (fallback si Room vide) */
    private final ApiService apiService;

    /** Executor mono-thread pour les opérations Room en arrière-plan */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // -------------------------------------------------------
    // LiveData exposée
    // -------------------------------------------------------

    /** Liste des spécialités de la branche sélectionnée, observée par le fragment */
    public LiveData<List<SpecialiteEntity>> specialites;

    /**
     * Résultat de la vérification opérationnelle.
     * true  → spécialité prête à jouer
     * false → spécialité non opérationnelle (message à afficher)
     */
    private final MutableLiveData<Boolean> specialiteOperationnelle = new MutableLiveData<>();

    public LiveData<Boolean> getSpecialiteOperationnelle() {
        return specialiteOperationnelle;
    }

    // -------------------------------------------------------
    // Constructeur
    // -------------------------------------------------------

    public ConfigurationViewModel(Application application) {
        super(application);
        specialiteRepository = new SpecialiteRepository(application);
        db         = AppDatabase.getInstance(application);
        apiService = RetrofitClient.getApiService();
    }

    // -------------------------------------------------------
    // Chargement des spécialités
    // -------------------------------------------------------

    /**
     * Charge les spécialités d'une branche depuis Room (offline-first)
     * et déclenche un sync réseau en arrière-plan pour mettre à jour Room.
     *
     * @param brancheId ID de la branche sélectionnée
     */
    public void chargerSpecialites(int brancheId) {
        // Observation Room — LiveData mise à jour automatiquement après sync
        specialites = specialiteRepository.getByBranche(brancheId);
        // Sync réseau en arrière-plan (met à jour Room, donc met à jour la LiveData)
        specialiteRepository.syncByBranche(brancheId);
    }

    // -------------------------------------------------------
    // Sélections joueur
    // -------------------------------------------------------

    /**
     * Enregistre la spécialité choisie dans PartieEnCours.
     * Le niveau de difficulté est initialisé à 1 par défaut.
     */
    public void choisirSpecialite(int specialiteId, String specialiteNom) {
        PartieEnCours.getInstance().setNiveauDifficulte(1);
    }

    /**
     * Enregistre le niveau de difficulté choisi dans PartieEnCours.
     *
     * @param niveau 1, 2 ou 3
     */
    public void choisirNiveau(int niveau) {
        PartieEnCours.getInstance().setNiveauDifficulte(niveau);
    }

    // -------------------------------------------------------
    // Vérification opérationnelle — Mode Normal
    // (Mystère Diagnostique / Diagnostic Solo / Défi Tournant)
    // -------------------------------------------------------

    /**
     * Vérifie si une spécialité est opérationnelle pour les modes normaux.
     * Une spécialité est opérationnelle si elle a au moins une carte
     * ET au moins un différentiel associé à ses cartes.
     *
     * Stratégie Room-First :
     *  - Données en Room → réponse immédiate, pas d'appel réseau
     *  - Room vide + autres cartes existent → non opérationnelle (sync déjà fait)
     *  - Room totalement vide → fallback API (première installation)
     *
     * @param specialiteId ID de la spécialité à vérifier
     */
    public void verifierSpecialiteOperationnelle(int specialiteId) {
        executor.execute(() -> {
            // Compter les cartes et différentiels pour cette spécialité
            int nbCartes = db.carteDao().countBySpecialite(specialiteId);
            int nbDiff   = db.differentielDao().countBySpecialite(specialiteId);

            if (nbCartes > 0 && nbDiff > 0) {
                // ✅ Cartes ET différentiels présents → opérationnelle
                specialiteOperationnelle.postValue(true);

            } else if (nbCartes > 0) {
                // ❌ Cartes présentes mais aucun différentiel → non opérationnelle
                specialiteOperationnelle.postValue(false);

            } else {
                // Room vide pour cette spécialité — sync déjà effectué ?
                int totalCartes = db.carteDao().countAll();
                if (totalCartes > 0) {
                    // D'autres spécialités ont des cartes → sync déjà fait
                    // Cette spécialité est vraiment vide → non opérationnelle immédiatement
                    specialiteOperationnelle.postValue(false);
                } else {
                    // Room entièrement vide → première installation → fallback API
                    verifierViaApi(specialiteId);
                }
            }
        });
    }

    /**
     * Fallback API pour les modes normaux — utilisé uniquement à la première installation.
     * Vérifie si la spécialité a au moins un différentiel côté serveur.
     *
     * @param specialiteId ID de la spécialité à vérifier
     */
    private void verifierViaApi(int specialiteId) {
        apiService.getDifferentielsBySpecialite(specialiteId)
                .enqueue(new retrofit2.Callback<List<DifferentielResponse>>() {

                    @Override
                    public void onResponse(
                            retrofit2.Call<List<DifferentielResponse>> call,
                            retrofit2.Response<List<DifferentielResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            specialiteOperationnelle.postValue(!response.body().isEmpty());
                        } else {
                            specialiteOperationnelle.postValue(false);
                        }
                    }

                    @Override
                    public void onFailure(
                            retrofit2.Call<List<DifferentielResponse>> call,
                            Throwable t) {
                        // Serveur inaccessible + Room vide → non opérationnelle
                        specialiteOperationnelle.postValue(false);
                    }
                });
    }

    // -------------------------------------------------------
    // Vérification opérationnelle — Mode QCM
    // -------------------------------------------------------

    /**
     * Vérifie si une spécialité est opérationnelle pour le mode QCM.
     * Une spécialité est opérationnelle en QCM si elle a au moins 10 questions.
     *
     * Stratégie Room-First :
     *  - Room a ≥ 10 questions → opérationnelle immédiatement
     *  - Room insuffisant + d'autres questions existent → sync déjà fait
     *    → cette spécialité n'a pas assez → non opérationnelle IMMÉDIATEMENT
     *  - Room totalement vide → première installation → fallback API
     *
     * @param specialiteId ID de la spécialité à vérifier
     */
    public void verifierSpecialiteOperationnelleQCM(int specialiteId) {
        executor.execute(() -> {
            // Compter les questions de cette spécialité dans Room
            int nbQuestions = db.questionDao().countBySpecialite(specialiteId);

            if (nbQuestions >= 10) {
                // ✅ Au moins 10 questions → opérationnelle
                specialiteOperationnelle.postValue(true);

            } else {
                // Pas assez de questions — sync déjà effectué ?
                int totalQuestions = db.questionDao().countAll();

                if (totalQuestions > 0) {
                    // D'autres spécialités ont des questions → sync déjà fait
                    // Cette spécialité n'a pas assez → non opérationnelle IMMÉDIATEMENT
                    // (pas d'appel API → pas d'attente hors ligne)
                    specialiteOperationnelle.postValue(false);
                } else {
                    // Room totalement vide → première installation → fallback API
                    verifierQCMViaApi(specialiteId);
                }
            }
        });
    }

    /**
     * Fallback API pour le mode QCM — uniquement à la première installation.
     * Vérifie si la spécialité a au moins 10 questions côté serveur.
     *
     * @param specialiteId ID de la spécialité à vérifier
     */
    private void verifierQCMViaApi(int specialiteId) {
        apiService.getQuestionsBySpecialite(specialiteId)
                .enqueue(new retrofit2.Callback<List<QuestionResponse>>() {

                    @Override
                    public void onResponse(
                            retrofit2.Call<List<QuestionResponse>> call,
                            retrofit2.Response<List<QuestionResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            // Opérationnelle si le serveur retourne au moins 10 questions
                            specialiteOperationnelle.postValue(response.body().size() >= 10);
                        } else {
                            specialiteOperationnelle.postValue(false);
                        }
                    }

                    @Override
                    public void onFailure(
                            retrofit2.Call<List<QuestionResponse>> call,
                            Throwable t) {
                        // Serveur inaccessible + Room insuffisant → non opérationnelle
                        specialiteOperationnelle.postValue(false);
                    }
                });
    }
}