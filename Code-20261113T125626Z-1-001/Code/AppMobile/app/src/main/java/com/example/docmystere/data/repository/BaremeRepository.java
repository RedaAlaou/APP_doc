package com.example.docmystere.data.repository;

import android.content.Context;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.dao.BaremeDao;
import com.example.docmystere.data.local.entity.BaremeEntity;
import com.example.docmystere.data.remote.ApiService;
import com.example.docmystere.data.remote.BaremeResponse;
import com.example.docmystere.data.remote.RetrofitClient;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository — Barème QCM.
 *
 * Offline-First :
 *   - Sync depuis GET /api/bareme?specialiteId=X
 *   - Stocké localement dans Room (table bareme)
 *   - Si serveur indisponible → barème local utilisé
 *   - Si serveur disponible   → barème mis à jour
 */
public class BaremeRepository {

    private final BaremeDao  baremeDao;
    private final ApiService apiService;

    public BaremeRepository(Context context) {
        this.baremeDao  = AppDatabase.getInstance(context).baremeDao();
        this.apiService = RetrofitClient.getApiService();
    }

    /** Sync barème d'une spécialité depuis le serveur puis sauvegarde en Room */
    public void syncBySpecialite(int specialiteId, Runnable onComplete) {
        apiService.getBaremeBySpecialite(specialiteId)
                .enqueue(new Callback<List<BaremeResponse>>() {

                    @Override
                    public void onResponse(Call<List<BaremeResponse>> call,
                                           Response<List<BaremeResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<BaremeResponse> body = response.body();
                            AppDatabase.dbExecutor.execute(() -> {
                                try {
                                    // Supprimer l'ancien barème de cette spécialité
                                    baremeDao.deleteBySpecialite(specialiteId);

                                    // Mapper les réponses en entités Room
                                    List<BaremeEntity> baremes = new ArrayList<>();
                                    for (BaremeResponse br : body) {
                                        BaremeEntity b = new BaremeEntity();
                                        b.specialiteId           = br.specialiteId;
                                        b.nbBonnesReponses       = br.nbBonnesReponses;
                                        b.pointsBonneReponse     = br.pointsBonneReponse;
                                        b.pointsMauvaiseReponse  = br.pointsMauvaiseReponse;
                                        b.pointsBonneNonCochee   = br.pointsBonneNonCochee;
                                        baremes.add(b);
                                    }
                                    baremeDao.insertAll(baremes);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                if (onComplete != null) onComplete.run();
                            });
                        } else {
                            if (onComplete != null) onComplete.run();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<BaremeResponse>> call, Throwable t) {
                        // Serveur indisponible → barème local utilisé
                        if (onComplete != null) onComplete.run();
                    }
                });
    }
}