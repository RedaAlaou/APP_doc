package com.example.docmystere.data.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.dao.SpecialiteDao;
import com.example.docmystere.data.local.entity.SpecialiteEntity;
import com.example.docmystere.data.remote.ApiService;
import com.example.docmystere.data.remote.RetrofitClient;
import com.example.docmystere.data.remote.SpecialiteResponse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository — Spécialités médicales.
 *
 * Offline-First :
 *   - Sync depuis GET /api/specialites ou /api/specialites?brancheId=X
 *   - Stocké localement dans Room (table specialite)
 *   - Images des icônes téléchargées en local (filesDir/images/)
 *   - Si serveur indisponible → données locales utilisées
 */
public class SpecialiteRepository {

    private final SpecialiteDao specialiteDao;
    private final ApiService    apiService;
    private final Context       context;

    public SpecialiteRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.specialiteDao = db.specialiteDao();
        this.apiService    = RetrofitClient.getApiService();
        this.context       = context.getApplicationContext();
    }

    // -------------------------------------------------------
    // Lecture locale (LiveData)
    // -------------------------------------------------------

    public LiveData<List<SpecialiteEntity>> getByBranche(int brancheId) {
        return specialiteDao.getByBranche(brancheId);
    }

    public LiveData<List<SpecialiteEntity>> getAll() {
        return specialiteDao.getAll();
    }

    // -------------------------------------------------------
    // Synchronisation depuis le serveur
    // -------------------------------------------------------

    /** Sync toutes les spécialités (toutes branches) */
    public void syncAll() {
        apiService.getSpecialites().enqueue(new Callback<List<SpecialiteResponse>>() {
            @Override
            public void onResponse(Call<List<SpecialiteResponse>> call,
                                   Response<List<SpecialiteResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<SpecialiteEntity> entities = toEntities(response.body());
                    AppDatabase.dbExecutor.execute(() -> {
                        try {
                            specialiteDao.deleteAll();
                            specialiteDao.insertAll(entities);
                            // Télécharger les icônes en local
                            for (SpecialiteEntity e : entities) {
                                if (e.icone != null) {
                                    String host = com.example.docmystere.data.remote.RetrofitClient.hote();
                                    telechargerImage(host + e.icone, e.icone);
                                }
                            }
                        } catch (Exception ex) {
                            // Protection FK — branches pas encore syncées
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<List<SpecialiteResponse>> call, Throwable t) {
                // Serveur indisponible → données locales utilisées
            }
        });
    }

    /** Sync les spécialités d'une branche uniquement */
    public void syncByBranche(int brancheId) {
        apiService.getSpecialitesByBranche(brancheId)
                .enqueue(new Callback<List<SpecialiteResponse>>() {
                    @Override
                    public void onResponse(Call<List<SpecialiteResponse>> call,
                                           Response<List<SpecialiteResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<SpecialiteEntity> entities = toEntities(response.body());
                            AppDatabase.dbExecutor.execute(() -> {
                                try {
                                    // Supprimer seulement la branche concernée
                                    specialiteDao.deleteByBranche(brancheId);
                                    specialiteDao.insertAll(entities);
                                    // Télécharger les icônes en local
                                    for (SpecialiteEntity e : entities) {
                                        if (e.icone != null) {
                                            String host = com.example.docmystere.data.remote.RetrofitClient.hote();
                                            telechargerImage(host + e.icone, e.icone);
                                        }
                                    }
                                } catch (Exception ex) {
                                    // Protection FK
                                }
                            });
                        }
                    }

                    @Override
                    public void onFailure(Call<List<SpecialiteResponse>> call, Throwable t) {
                        // Serveur indisponible → données locales utilisées
                    }
                });
    }

    // -------------------------------------------------------
    // Téléchargement des icônes en local
    // -------------------------------------------------------

    /**
     * Télécharge une image depuis l'URL et la stocke dans filesDir/images/.
     * Ne re-télécharge pas si le fichier existe déjà.
     *
     * @param urlStr  URL complète de l'image
     * @param icone   Chemin relatif de l'icône (pour extraire le nom du fichier)
     */
    public void telechargerImage(String urlStr, String icone) {
        try {
            String filename = icone.substring(icone.lastIndexOf('/') + 1);
            File dir = new File(context.getFilesDir(), "images");
            if (!dir.exists()) dir.mkdirs();
            File dest = new File(dir, filename);
            if (dest.exists()) return; // Déjà téléchargée

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);
            conn.connect();
            if (conn.getResponseCode() == 200) {
                InputStream    is  = conn.getInputStream();
                FileOutputStream fos = new FileOutputStream(dest);
                byte[] buf = new byte[8192];
                int len;
                while ((len = is.read(buf)) != -1) fos.write(buf, 0, len);
                fos.close();
                is.close();
            }
            conn.disconnect();
        } catch (Exception e) {
            // Serveur éteint — pas grave, icône locale absente
        }
    }

    // -------------------------------------------------------
    // Mapping réponse API → entité Room
    // -------------------------------------------------------

    /**
     * Convertit une liste de SpecialiteResponse en entités Room.
     * Inclut scoreFinal pour le calcul du score QCM.
     */
    private List<SpecialiteEntity> toEntities(List<SpecialiteResponse> responses) {
        List<SpecialiteEntity> entities = new ArrayList<>();
        for (SpecialiteResponse r : responses) {
            SpecialiteEntity e = new SpecialiteEntity();
            e.id          = r.id;
            e.nom         = r.nom;
            e.icone       = r.icone;
            e.description = r.description;
            e.brancheId   = r.brancheId;
            e.scoreFinal  = r.scoreFinal > 0 ? r.scoreFinal : 20f; // ✅ défaut 20 si non défini
            entities.add(e);
        }
        return entities;
    }
}