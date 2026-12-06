package com.example.docmystere.data.remote;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Singleton Retrofit avec timeout court.
 *
 * Timeouts :
 *   - connect : 5s  → délai pour établir la connexion
 *   - read    : 5s  → délai pour recevoir la réponse
 *   - write   : 5s  → délai pour envoyer la requête
 *
 * Si le serveur ne répond pas dans ce délai → onFailure()
 * → fallback Room automatique (Offline-First)
 *
 * BASE_URL :
 *   Émulateur  : http://10.0.2.2:8081/docmystere-backoffice/
 *   Téléphone  : http://192.168.100.36:8081/docmystere-backoffice/
 *   Production : https://docmystere.railway.app/
 *   "http://localhost:8081/docmystere-backoffice/"
 */
public class RetrofitClient {

    /** Défini dans gradle.properties (docmystere.baseUrl) — une seule source pour toute l'app. */
    public static final String BASE_URL = com.docmystere.BuildConfig.BASE_URL;

    /**
     * Partie "http://hote:port" de BASE_URL (sans le chemin).
     * Utilisé pour les icônes dont le chemin complet est stocké en base.
     */
    public static String hote() {
        okhttp3.HttpUrl url = okhttp3.HttpUrl.parse(BASE_URL);
        if (url == null) return "";
        String port = (url.port() == okhttp3.HttpUrl.defaultPort(url.scheme())) ? "" : ":" + url.port();
        return url.scheme() + "://" + url.host() + port;
    }

    private static volatile ApiService INSTANCE;
    private static android.content.Context appContext;

    /** À appeler au démarrage (MainActivity) pour activer les données embarquées. */
    public static void init(android.content.Context context) {
        appContext = context.getApplicationContext();
    }

    public static ApiService getApiService() {
        if (INSTANCE == null) {
            synchronized (RetrofitClient.class) {
                if (INSTANCE == null) {

                    // Client HTTP avec timeout court
                    // → si serveur indisponible : onFailure() en 5s max
                    // → au lieu des 30s par défaut
                    OkHttpClient.Builder builder = new OkHttpClient.Builder()
                            .connectTimeout(5, TimeUnit.SECONDS)
                            .readTimeout(5,    TimeUnit.SECONDS)
                            .writeTimeout(5,   TimeUnit.SECONDS);

                    // Serveur injoignable → réponses lues depuis assets/seed/
                    if (appContext != null) {
                        builder.addInterceptor(new DonneesEmbarqueesInterceptor(appContext));
                    }
                    OkHttpClient httpClient = builder.build();

                    Retrofit retrofit = new Retrofit.Builder()
                             .baseUrl(BASE_URL)
                            .client(httpClient)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();

                    INSTANCE = retrofit.create(ApiService.class);
                }
            }
        }
        return INSTANCE;
    }
}