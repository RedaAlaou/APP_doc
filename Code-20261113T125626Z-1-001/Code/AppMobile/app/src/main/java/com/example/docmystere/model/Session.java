package com.example.docmystere.model;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

/**
 * Session de jeu = un groupe de joueurs qui enchaîne plusieurs manches.
 *
 *  - Les joueurs inscrits sont conservés d'une manche à l'autre.
 *  - Les scores se cumulent comme un tableau de championnat.
 *  - On peut ajouter / retirer un joueur avant de relancer une manche.
 *  - « Nouvelle session » remet tout à zéro (changement de groupe).
 *
 * La session est sauvegardée dans les SharedPreferences : elle survit à la
 * fermeture de l'application et au redémarrage du téléphone.
 *
 * Chaque joueur reçoit un numéro fixe (J1, J2…) utilisé quand l'anonymisation
 * des données de thèse est activée.
 */
public class Session {

    private static final String PREFS = "docmystere_session";
    private static final String CLE   = "session_json";
    private static Session instance;

    /** Un joueur de la session et son cumul. */
    public static class JoueurSession {
        public String nom;
        public int    avatarId;
        public String avatarNom;
        public String avatarRes;
        public int    numero;       // J1, J2… stable pendant toute la session
        public int    scoreCumule;
        public int    manches;
        public int    victoires;

        public Avatar avatar() { return new Avatar(avatarId, avatarNom, avatarRes); }
        public String pseudo() { return "J" + numero; }
    }

    // Données sauvegardées
    private long   id = System.currentTimeMillis();
    private int    manchesJouees = 0;
    private int    prochainNumero = 1;
    private List<JoueurSession> joueurs = new ArrayList<>();
    private List<Integer> cartesJouees = new ArrayList<>();

    private transient Context appContext;

    // ===================================================
    // ACCÈS
    // ===================================================
    public static synchronized Session get(Context context) {
        if (instance == null) {
            Context app = context.getApplicationContext();
            String json = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(CLE, null);
            Session s = null;
            if (json != null) {
                try { s = new Gson().fromJson(json, Session.class); } catch (Exception ignored) {}
            }
            instance = s != null ? s : new Session();
            instance.appContext = app;
        }
        return instance;
    }

    private void sauvegarder() {
        if (appContext == null) return;
        SharedPreferences.Editor e = appContext
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
        e.putString(CLE, new Gson().toJson(this));
        e.apply();
    }

    // ===================================================
    // ÉTAT
    // ===================================================
    public boolean estActive()        { return !joueurs.isEmpty(); }
    public long    getId()            { return id; }
    public int     getManchesJouees() { return manchesJouees; }
    /** Numéro de la manche qui va être (ou est en train d'être) jouée. */
    public int     getMancheCourante() { return manchesJouees + 1; }
    public List<JoueurSession> getJoueurs() { return new ArrayList<>(joueurs); }
    public List<Integer> getCartesJouees()  { return new ArrayList<>(cartesJouees); }

    public JoueurSession trouver(String nom) {
        if (nom == null) return null;
        for (JoueurSession j : joueurs) if (j.nom.equalsIgnoreCase(nom.trim())) return j;
        return null;
    }

    /** Pseudo J1, J2… d'un joueur (ou son nom s'il n'est pas dans la session). */
    public String pseudo(String nom) {
        JoueurSession j = trouver(nom);
        return j != null ? j.pseudo() : nom;
    }

    // ===================================================
    // JOUEURS
    // ===================================================

    /**
     * Synchronise la liste des joueurs de la session avec ceux saisis
     * pour la prochaine manche : les anciens gardent leur cumul et leur
     * numéro, les nouveaux sont ajoutés, les absents sont retirés.
     */
    public void definirJoueurs(List<Joueur> liste) {
        List<JoueurSession> nouvelle = new ArrayList<>();
        for (Joueur j : liste) {
            JoueurSession js = trouver(j.getNom());
            if (js == null) {
                js = new JoueurSession();
                js.nom = j.getNom();
                js.numero = prochainNumero++;
            }
            if (j.getAvatar() != null) {
                js.avatarId  = j.getAvatar().getId();
                js.avatarNom = j.getAvatar().getNom();
                js.avatarRes = j.getAvatar().getImageRes();
            }
            nouvelle.add(js);
        }
        joueurs.clear();
        joueurs.addAll(nouvelle);
        sauvegarder();
    }

    /** Reconstruit des Joueur « neufs » (score de manche à 0) pour une nouvelle manche. */
    public List<Joueur> versJoueurs() {
        List<Joueur> liste = new ArrayList<>();
        for (JoueurSession js : joueurs) liste.add(new Joueur(js.nom, js.avatar()));
        return liste;
    }

    // ===================================================
    // FIN DE MANCHE
    // ===================================================

    /**
     * Ajoute les points de la manche au cumul de chaque joueur.
     * @param joueursPartie joueurs de la manche (avec leur score de manche)
     * @param gagnants      noms des joueurs au meilleur score
     * @param carteId       carte jouée (pour éviter de la reproposer)
     */
    public void enregistrerManche(List<Joueur> joueursPartie, List<String> gagnants, int carteId) {
        for (Joueur j : joueursPartie) {
            JoueurSession js = trouver(j.getNom());
            if (js == null) continue;
            js.scoreCumule += j.getScore();
            js.manches++;
            if (gagnants.contains(j.getNom())) js.victoires++;
        }
        manchesJouees++;
        if (carteId > 0 && !cartesJouees.contains(carteId)) cartesJouees.add(carteId);
        sauvegarder();
    }

    /** Classement cumulé (championnat), meilleur score en premier. */
    public List<JoueurSession> classement() {
        List<JoueurSession> c = new ArrayList<>(joueurs);
        c.sort((a, b) -> b.scoreCumule != a.scoreCumule
                ? b.scoreCumule - a.scoreCumule
                : b.victoires - a.victoires);
        return c;
    }

    /** Remet tout à zéro (changement de groupe). */
    public void nouvelleSession() {
        id = System.currentTimeMillis();
        manchesJouees = 0;
        prochainNumero = 1;
        joueurs.clear();
        cartesJouees.clear();
        sauvegarder();
    }
}
