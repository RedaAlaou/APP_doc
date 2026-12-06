package com.example.docmystere.data.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.dao.CarteDao;
import com.example.docmystere.data.local.entity.CarteEntity;
import com.example.docmystere.data.remote.ApiService;
import com.example.docmystere.data.remote.CarteResponse;
import com.example.docmystere.data.remote.RetrofitClient;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository Cartes — pattern Offline-First.
 *
 * Flux :
 *   → getBySpecialite() retourne le LiveData Room immédiatement
 *   → syncBySpecialite() appelle l'API en arrière-plan
 *   → Room se met à jour → LiveData notifie l'UI silencieusement
 *
 * Pendant une partie → on utilise getById() directement depuis Room
 * API désactivée pendant le jeu (zéro interruption)
 */
public class CarteRepository {

    private final CarteDao   carteDao;
    private final ApiService apiService;

    public CarteRepository(Context context) {
        AppDatabase db  = AppDatabase.getInstance(context);
        this.carteDao   = db.carteDao();
        this.apiService = RetrofitClient.getApiService();
    }

    // ===================================================
    // LIRE — Offline-First
    // ===================================================

    /** Cartes d'une spécialité (LiveData → UI réactive) */
    public LiveData<List<CarteEntity>> getBySpecialite(int specialiteId) {
        return carteDao.getBySpecialite(specialiteId);
    }

    /** Toutes les cartes */
    public LiveData<List<CarteEntity>> getAll() {
        return carteDao.getAll();
    }

    /** Une carte par id — utilisée pendant la partie */
    public CarteEntity getById(int id) {
        return carteDao.getById(id);
    }

    /** Vérifier si Room est vide (première installation) */
    public boolean isEmpty() {
        return carteDao.count() == 0;
    }

    // ===================================================
    // SYNCHRONISER — en arrière-plan
    // ===================================================

    /**
     * Sync toutes les cartes depuis l'API.
     * Une fois les cartes insérées dans Room, le callback onSuccess
     * est appelé pour permettre la sync des différentiels dans le bon ordre.
     *
     * @param onSuccess callback appelé après insertion réussie dans Room
     */
    public void syncAll(Runnable onSuccess) {
        apiService.getCartes().enqueue(new Callback<List<CarteResponse>>() {
            @Override
            public void onResponse(Call<List<CarteResponse>> call,
                                   Response<List<CarteResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AppDatabase.dbExecutor.execute(() -> {
                        carteDao.deleteAll();
                        // Insérer les cartes dans Room
                        carteDao.insertAll(toEntities(response.body()));
                        // Notifier que les cartes sont prêtes
                        if (onSuccess != null) onSuccess.run();
                    });
                }
            }
            @Override
            public void onFailure(Call<List<CarteResponse>> call, Throwable t) {
                // Room prend le relais — pas d'interruption pour l'utilisateur
            }
        });
    }

    /**
     * Sync toutes les cartes sans callback (usage simple)
     */
    public void syncAll() {
        syncAll(null);
    }

    /**
     * Sync cartes d'une spécialité avec callback
     *
     * @param specialiteId ID de la spécialité
     * @param onSuccess    callback appelé après insertion réussie
     */
    public void syncBySpecialite(int specialiteId, Runnable onSuccess) {
        apiService.getCartesBySpecialite(specialiteId)
                .enqueue(new Callback<List<CarteResponse>>() {
                    @Override
                    public void onResponse(Call<List<CarteResponse>> call,
                                           Response<List<CarteResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            AppDatabase.dbExecutor.execute(() -> {
                                // Insérer les cartes dans Room
                                carteDao.insertAll(toEntities(response.body()));
                                // Notifier que les cartes sont prêtes
                                if (onSuccess != null) onSuccess.run();
                            });
                        }
                    }
                    @Override
                    public void onFailure(Call<List<CarteResponse>> call, Throwable t) {
                        // Room prend le relais
                    }
                });
    }

    /**
     * Sync cartes d'une spécialité sans callback (usage simple)
     */
    public void syncBySpecialite(int specialiteId) {
        syncBySpecialite(specialiteId, null);
    }

    // ===================================================
    // CONVERSION Response → Entity
    // ===================================================
    private List<CarteEntity> toEntities(List<CarteResponse> responses) {
        List<CarteEntity> entities = new ArrayList<>();
        for (CarteResponse r : responses) {
            CarteEntity e = new CarteEntity();
            e.id              = r.id;
            e.specialiteId    = r.specialiteId;
            e.specialiteNom   = r.specialiteNom;
            e.nom             = r.nom;
            e.categorie       = r.categorie;
            e.appareil        = r.appareil;
            e.localisation    = r.localisation;
            e.fonction        = r.fonction;
            e.contexte        = r.contexte;
            e.definition      = r.definition;
            e.signesCliniques = r.signesCliniques;
            e.pieges          = r.pieges;
            e.resume          = r.resume;
            entities.add(e);
        }
        return entities;
    }
}