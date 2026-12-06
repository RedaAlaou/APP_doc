package com.example.docmystere.data.remote;

import android.content.Context;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Données embarquées dans l'APK (mode hors-ligne complet).
 *
 * Si le backoffice est injoignable (téléphone d'un autre utilisateur,
 * pas d'internet, serveur éteint…), la réponse est lue depuis
 * assets/seed/ au lieu du serveur. Les repositories reçoivent alors
 * exactement le même JSON que celui du serveur et remplissent Room
 * comme d'habitude — aucun autre code n'a besoin de changer.
 *
 * Nom du fichier pour une URL :
 *   api/branches                  → seed/api/branches.json
 *   api/questions?specialiteId=3  → seed/api/questions_specialiteId_3.json
 *
 * Les fichiers sont générés par tools/export_donnees_app.py
 * à partir du backoffice en marche.
 */
public class DonneesEmbarqueesInterceptor implements Interceptor {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final Context context;

    public DonneesEmbarqueesInterceptor(Context context) {
        this.context = context.getApplicationContext();
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        try {
            return chain.proceed(request);
        } catch (IOException erreurReseau) {
            byte[] donnees = lireAsset(nomAsset(request.url()));
            if (donnees == null) throw erreurReseau; // pas de copie → comportement normal
            return new Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK (données embarquées)")
                    .body(ResponseBody.create(JSON, donnees))
                    .build();
        }
    }

    /** Construit le chemin de l'asset correspondant à une URL de l'API. */
    static String nomAsset(HttpUrl url) {
        // Dernier segment "api/xxx" du chemin, quel que soit le contexte Tomcat
        java.util.List<String> segments = url.pathSegments();
        StringBuilder nom = new StringBuilder("seed/api/");
        nom.append(segments.isEmpty() ? "" : segments.get(segments.size() - 1));
        for (String param : new java.util.TreeSet<>(url.queryParameterNames())) {
            nom.append('_').append(param).append('_').append(url.queryParameter(param));
        }
        return nom.append(".json").toString();
    }

    private byte[] lireAsset(String chemin) {
        try (InputStream in = context.getAssets().open(chemin);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            return out.toByteArray();
        } catch (IOException absent) {
            return null;
        }
    }
}
