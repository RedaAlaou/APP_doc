package com.example.docmystere.data.repository;

import android.content.Context;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.dao.QuestionDao;
import com.example.docmystere.data.local.entity.ChoixReponseEntity;
import com.example.docmystere.data.local.entity.QuestionEntity;
import com.example.docmystere.data.remote.ApiService;
import com.example.docmystere.data.remote.ChoixReponseResponse;
import com.example.docmystere.data.remote.QuestionResponse;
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

/**
 * Repository — Questions QCM.
 *
 * Offline-First :
 *   - Sync depuis GET /api/questions?specialiteId=X
 *   - Questions + choix stockés dans Room (tables question + choix_reponse)
 *   - Images JPEG téléchargées en local (filesDir/images/questions/)
 *   - Si serveur indisponible → données locales + images locales utilisées
 *   - Si serveur disponible   → données mises à jour
 */
public class QuestionRepository {

    private final QuestionDao questionDao;
    private final ApiService  apiService;
    private final Context     context; // ✅ nécessaire pour le téléchargement des images

    public QuestionRepository(Context context) {
        this.questionDao = AppDatabase.getInstance(context).questionDao();
        this.apiService  = RetrofitClient.getApiService();
        this.context     = context.getApplicationContext();
    }

    // -------------------------------------------------------
    // Lecture locale
    // -------------------------------------------------------

    /** Retourne le nombre de questions disponibles pour une spécialité */
    public int countBySpecialite(int specialiteId) {
        return questionDao.countBySpecialite(specialiteId);
    }

    // -------------------------------------------------------
    // Synchronisation depuis le serveur
    // -------------------------------------------------------

    /**
     * Sync questions + choix d'une spécialité depuis le serveur.
     * Télécharge également les images JPEG en local pour le mode hors ligne.
     *
     * @param specialiteId ID de la spécialité à synchroniser
     * @param onComplete   Callback appelé après la sync (succès ou échec)
     */
    public void syncBySpecialite(int specialiteId, Runnable onComplete) {
        apiService.getQuestionsBySpecialite(specialiteId)
                .enqueue(new Callback<List<QuestionResponse>>() {

                    @Override
                    public void onResponse(Call<List<QuestionResponse>> call,
                                           Response<List<QuestionResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<QuestionResponse> body = response.body();
                            AppDatabase.dbExecutor.execute(() -> {
                                try {
                                    // Supprimer les anciennes données (choix en premier — FK)
                                    questionDao.deleteChoixBySpecialite(specialiteId);
                                    questionDao.deleteBySpecialite(specialiteId);

                                    List<QuestionEntity>     questions = new ArrayList<>();
                                    List<ChoixReponseEntity> choix     = new ArrayList<>();

                                    for (QuestionResponse qr : body) {
                                        // Mapper la question
                                        QuestionEntity q = new QuestionEntity();
                                        q.id        = qr.id;
                                        q.carteId   = qr.carteId;
                                        q.enonce    = qr.enonce;
                                        q.imagePath = qr.imagePath; // null si pas d'image
                                        questions.add(q);

                                        // ✅ Télécharger l'image en local si présente
                                        if (qr.imagePath != null && !qr.imagePath.isEmpty()) {
                                            String baseUrl = com.example.docmystere.data.remote.RetrofitClient.BASE_URL;
                                            String imageUrl = baseUrl
                                                    + "uploads/questions/"
                                                    + qr.imagePath;
                                            telechargerImageQuestion(imageUrl, qr.imagePath);
                                        }

                                        // Mapper les choix de réponses (jusqu'à 10)
                                        if (qr.choix != null) {
                                            for (ChoixReponseResponse cr : qr.choix) {
                                                ChoixReponseEntity c = new ChoixReponseEntity();
                                                c.id           = cr.id;
                                                c.questionId   = cr.questionId;
                                                c.texte        = cr.texte;
                                                c.bonneReponse = cr.bonneReponse;
                                                choix.add(c);
                                            }
                                        }
                                    }

                                    questionDao.insertQuestions(questions);
                                    questionDao.insertChoix(choix);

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
                    public void onFailure(Call<List<QuestionResponse>> call, Throwable t) {
                        // Serveur indisponible → données locales utilisées
                        if (onComplete != null) onComplete.run();
                    }
                });
    }

    // -------------------------------------------------------
    // Téléchargement des images en local
    // -------------------------------------------------------

    /**
     * Télécharge une image de question en local pour le mode hors ligne.
     * Stockée dans filesDir/images/questions/
     * Ne re-télécharge pas si le fichier existe déjà.
     *
     * @param urlStr    URL complète de l'image sur le serveur
     * @param imagePath Nom du fichier JPEG (ex: "uuid.jpg")
     */
    private void telechargerImageQuestion(String urlStr, String imagePath) {
        try {
            // Créer le dossier de destination si inexistant
            File dir = new File(context.getFilesDir(), "images/questions");
            if (!dir.exists()) dir.mkdirs();

            File dest = new File(dir, imagePath);
            if (dest.exists()) return; // Déjà téléchargée — pas de re-téléchargement

            URL               url  = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);
            conn.connect();

            if (conn.getResponseCode() == 200) {
                InputStream      is  = conn.getInputStream();
                FileOutputStream fos = new FileOutputStream(dest);
                byte[] buf = new byte[8192];
                int    len;
                while ((len = is.read(buf)) != -1) fos.write(buf, 0, len);
                fos.close();
                is.close();
            }
            conn.disconnect();

        } catch (Exception e) {
            // Serveur éteint ou image introuvable — sera chargée via URL si connecté
        }
    }
}