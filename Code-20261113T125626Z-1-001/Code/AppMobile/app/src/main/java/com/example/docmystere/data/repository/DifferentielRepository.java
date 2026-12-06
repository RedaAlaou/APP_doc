package com.example.docmystere.data.repository;

import android.content.Context;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.dao.DifferentielDao;
import com.example.docmystere.data.local.entity.DifferentielEntity;
import com.example.docmystere.data.remote.ApiService;
import com.example.docmystere.data.remote.DifferentielResponse;
import com.example.docmystere.data.remote.RetrofitClient;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository Différentiels — pattern Offline-First.
 *
 * IMPORTANT : Les différentiels référencent des cartes via foreign key.
 * Il faut donc toujours synchroniser les cartes AVANT les différentiels.
 *
 * Flux :
 *   → syncAfterCartes() attend que les cartes soient dans Room
 *   → puis insère les différentiels sans violation de contrainte
 */
public class DifferentielRepository {

    private final DifferentielDao differentielDao;
    private final ApiService      apiService;
    private final CarteRepository carteRepository;

    public DifferentielRepository(Context context) {
        AppDatabase db       = AppDatabase.getInstance(context);
        this.differentielDao = db.differentielDao();
        this.apiService      = RetrofitClient.getApiService();
        // Référence au CarteRepository pour garantir l'ordre de sync
        this.carteRepository = new CarteRepository(context);
    }

    // ===================================================
    // SYNCHRONISER — en arrière-plan
    // ===================================================

    /**
     * Synchronise tous les différentiels depuis l'API.
     * Attend d'abord que toutes les cartes soient dans Room
     * pour éviter la violation de contrainte de clé étrangère.
     */
    public void syncAll() {
        // Étape 1 : sync les cartes, puis sync les différentiels dans le callback
        carteRepository.syncAll(() -> {
            apiService.getDifferentiels().enqueue(new Callback<List<DifferentielResponse>>() {
                @Override
                public void onResponse(Call<List<DifferentielResponse>> call,
                                       Response<List<DifferentielResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        // Étape 2 : insérer les différentiels après les cartes
                        AppDatabase.dbExecutor.execute(() ->
                                differentielDao.insertAll(toEntities(response.body()))
                        );
                    }
                }
                @Override
                public void onFailure(Call<List<DifferentielResponse>> call, Throwable t) {
                    // Room prend le relais — pas d'interruption pour l'utilisateur
                }
            });
        });
    }

    /**
     * Synchronise les différentiels d'une spécialité depuis l'API.
     * Attend d'abord que les cartes de cette spécialité soient dans Room.
     *
     * @param specialiteId ID de la spécialité concernée
     */
    public void syncBySpecialite(int specialiteId) {
        // Étape 1 : sync les cartes de cette spécialité
        carteRepository.syncBySpecialite(specialiteId, () -> {
            apiService.getDifferentielsBySpecialite(specialiteId)
                    .enqueue(new Callback<List<DifferentielResponse>>() {
                        @Override
                        public void onResponse(Call<List<DifferentielResponse>> call,
                                               Response<List<DifferentielResponse>> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                // Étape 2 : insérer les différentiels après les cartes
                                AppDatabase.dbExecutor.execute(() ->
                                        differentielDao.insertAll(toEntities(response.body()))
                                );
                            }
                        }
                        @Override
                        public void onFailure(Call<List<DifferentielResponse>> call, Throwable t) {
                            // Room prend le relais
                        }
                    });
        });
    }

    // ===================================================
    // CONVERSION Response → Entity
    // ===================================================

    /** Convertit les réponses API en entités Room */
    private List<DifferentielEntity> toEntities(List<DifferentielResponse> responses) {
        List<DifferentielEntity> entities = new ArrayList<>();
        for (DifferentielResponse r : responses) {
            entities.add(new DifferentielEntity(r.carteId, r.differentielId));
        }
        return entities;
    }
}