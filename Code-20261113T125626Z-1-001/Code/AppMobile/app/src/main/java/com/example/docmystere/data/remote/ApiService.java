package com.example.docmystere.data.remote;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Interface Retrofit — définit les appels API REST vers le back-office.
 * Retrofit génère automatiquement l'implémentation.
 *
 * Base URL : définie dans RetrofitClient
 *   Émulateur   → http://10.0.2.2:8081/docmystere-backoffice/
 *   Téléphone   → http://localhost:8081/docmystere-backoffice/ (avec adb reverse)
 */
public interface ApiService {

    // ===================================================
    // BRANCHES
    // GET /api/branches → toutes les branches
    // ===================================================
    @GET("api/branches")
    Call<List<BrancheResponse>> getBranches();

    // ===================================================
    // SPECIALITES
    // GET /api/specialites          → toutes les spécialités
    // GET /api/specialites?brancheId=X → par branche
    // ===================================================
    @GET("api/specialites")
    Call<List<SpecialiteResponse>> getSpecialites();

    @GET("api/specialites")
    Call<List<SpecialiteResponse>> getSpecialitesByBranche(
            @Query("brancheId") int brancheId
    );

    // ===================================================
    // CARTES
    // GET /api/cartes               → toutes les cartes
    // GET /api/cartes?specialiteId=X → par spécialité
    // ===================================================
    @GET("api/cartes")
    Call<List<CarteResponse>> getCartes();

    @GET("api/cartes")
    Call<List<CarteResponse>> getCartesBySpecialite(
            @Query("specialiteId") int specialiteId
    );

    // ===================================================
    // DIFFERENTIELS
    // GET /api/differentiels                → tous les différentiels
    // GET /api/differentiels?specialiteId=X → par spécialité
    // ===================================================
    @GET("api/differentiels")
    Call<List<DifferentielResponse>> getDifferentiels();

    @GET("api/differentiels")
    Call<List<DifferentielResponse>> getDifferentielsBySpecialite(
            @Query("specialiteId") int specialiteId
    );

    // ===================================================
    // QUESTIONS QCM
    // GET /api/questions?specialiteId=X → par spécialité
    // Retourne les questions avec leurs choix de réponses
    // ===================================================
    @GET("api/questions")
    Call<List<QuestionResponse>> getQuestionsBySpecialite(
            @Query("specialiteId") int specialiteId
    );

    // ===================================================
    // BARÈME QCM ✅
    // GET /api/bareme?specialiteId=X → barème d'une spécialité
    // Retourne les règles de calcul du score par nb bonnes réponses
    // ===================================================
    @GET("api/bareme")
    Call<List<BaremeResponse>> getBaremeBySpecialite(
            @Query("specialiteId") int specialiteId
    );
}