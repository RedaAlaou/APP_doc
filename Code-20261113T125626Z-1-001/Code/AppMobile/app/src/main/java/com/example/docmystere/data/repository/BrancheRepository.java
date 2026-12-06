package com.example.docmystere.data.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.dao.BrancheDao;
import com.example.docmystere.data.local.entity.BrancheEntity;
import com.example.docmystere.data.remote.ApiService;
import com.example.docmystere.data.remote.BrancheResponse;
import com.example.docmystere.data.remote.RetrofitClient;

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

public class BrancheRepository {

    private final BrancheDao brancheDao;
    private final ApiService apiService;
    private final Context    context;

    public BrancheRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.brancheDao = db.brancheDao();
        this.apiService = RetrofitClient.getApiService();
        this.context    = context.getApplicationContext();
    }

    public LiveData<List<BrancheEntity>> getBranches() {
        return brancheDao.getAll();
    }

    // Surcharge sans callback (compatibilité)
    public void syncBranches() {
        syncBranches(null);
    }

    // Surcharge avec callback — appelé après que les branches sont en base
    public void syncBranches(Runnable onComplete) {
        apiService.getBranches().enqueue(new Callback<List<BrancheResponse>>() {
            @Override
            public void onResponse(Call<List<BrancheResponse>> call,
                                   Response<List<BrancheResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<BrancheEntity> entities = new ArrayList<>();
                    for (BrancheResponse r : response.body()) {
                        BrancheEntity e = new BrancheEntity();
                        e.id    = r.id;
                        e.nom   = r.nom;
                        e.icone = r.icone;
                        entities.add(e);
                    }
                    AppDatabase.dbExecutor.execute(() -> {
                        brancheDao.deleteAll();
                        brancheDao.insertAll(entities);
                        for (BrancheEntity e : entities) {
                            if (e.icone != null) {
                                String host = com.example.docmystere.data.remote.RetrofitClient.hote();
                                telechargerImage(host + e.icone, e.icone);
                            }
                        }
                        // ✅ Branches commitées → déclencher le sync suivant
                        if (onComplete != null) onComplete.run();
                    });
                } else {
                    // Réponse vide ou erreur serveur
                    if (onComplete != null) onComplete.run();
                }
            }

            @Override
            public void onFailure(Call<List<BrancheResponse>> call, Throwable t) {
                // Serveur OFF — callback quand même pour ne pas bloquer
                if (onComplete != null) onComplete.run();
            }
        });
    }

    public void telechargerImage(String urlStr, String icone) {
        try {
            String filename = icone.substring(icone.lastIndexOf('/') + 1);
            File dir = new File(context.getFilesDir(), "images");
            if (!dir.exists()) dir.mkdirs();
            File dest = new File(dir, filename);
            if (dest.exists()) return;

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);
            conn.connect();
            if (conn.getResponseCode() == 200) {
                InputStream is = conn.getInputStream();
                FileOutputStream fos = new FileOutputStream(dest);
                byte[] buf = new byte[8192];
                int len;
                while ((len = is.read(buf)) != -1) fos.write(buf, 0, len);
                fos.close();
                is.close();
            }
            conn.disconnect();
        } catch (Exception e) {
          //  if (onComplete != null) onComplete.run(); // ← À SUPPRIMER, mauvaise variable
        }
    }
}