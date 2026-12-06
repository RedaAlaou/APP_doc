package com.example.docmystere.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.entity.PartieHistoriqueEntity;
import com.example.docmystere.model.CartePathologie;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.Session;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Historique des parties pour les tests de thèse :
 *   - enregistrement automatique à la fin de chaque partie (Room → survit
 *     à la fermeture de l'app et au redémarrage du téléphone) ;
 *   - mise à jour du cumul de la Session (championnat) ;
 *   - export CSV (une ligne par partie, séparateur « ; » pour Excel FR).
 */
public class HistoriqueRepository {

    private static final String PREFS = "docmystere_reglages";
    private static final String CLE_ANONYME = "anonymiser_noms";

    private final Context context;
    private final AppDatabase db;

    public HistoriqueRepository(Context context) {
        this.context = context.getApplicationContext();
        this.db = AppDatabase.getInstance(this.context);
    }

    // ===================================================
    // RÉGLAGE : ANONYMISATION
    // ===================================================
    public static boolean isAnonymise(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(CLE_ANONYME, false);
    }

    public static void setAnonymise(Context c, boolean actif) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(CLE_ANONYME, actif).apply();
    }

    public LiveData<List<PartieHistoriqueEntity>> getAll() {
        return db.partieHistoriqueDao().getAll();
    }

    // ===================================================
    // FIN DE PARTIE
    // ===================================================

    /**
     * À appeler une fois quand le classement s'affiche.
     * Met à jour la session (cumul) et enregistre la partie dans l'historique.
     * Sans effet si la partie a déjà été enregistrée.
     *
     * @return les noms des gagnants (meilleur score de la manche)
     */
    public List<String> enregistrerFinDePartie() {
        PartieEnCours partie = PartieEnCours.getInstance();
        List<Joueur> classement = partie.getClassement();
        List<String> gagnants = meilleursScores(classement);
        if (partie.isResultatEnregistre() || classement.isEmpty()) return gagnants;
        partie.setResultatEnregistre(true);

        Session session = Session.get(context);
        boolean anonyme = isAnonymise(context);

        PartieHistoriqueEntity h = new PartieHistoriqueEntity();
        long maintenant = System.currentTimeMillis();
        h.sessionId     = session.getId();
        h.numeroManche  = session.getMancheCourante();
        h.dateDebut     = partie.getDateDebut() > 0 ? partie.getDateDebut() : maintenant;
        h.dureeSecondes = Math.max(0, (maintenant - h.dateDebut) / 1000);
        h.chapitre      = partie.getSpecialiteNom();
        CartePathologie carte = partie.getCarte();
        h.diagnostic    = carte != null ? carte.getNom() : null;
        h.mode          = libelleMode(partie.getNomMode());
        h.nbJoueurs     = classement.size();
        h.anonymise     = anonyme;
        h.campGagnant   = libelleCamp(partie.getResultatVictoire());

        // Joueurs dans l'ordre de la session (J1, J2…), pour des colonnes stables
        List<Joueur> ordre = new ArrayList<>(partie.getJoueurs());
        ordre.sort((a, b) -> numero(session, a) - numero(session, b));
        StringBuilder noms = new StringBuilder();
        StringBuilder pts  = new StringBuilder();
        for (Joueur j : ordre) {
            if (noms.length() > 0) { noms.append(" | "); pts.append(" | "); }
            noms.append(nomAffiche(session, j.getNom(), anonyme));
            pts.append(j.getScore());
        }
        h.joueurs = noms.toString();
        h.scores  = pts.toString();

        StringBuilder g = new StringBuilder();
        for (String n : gagnants) {
            if (g.length() > 0) g.append(" / ");
            g.append(nomAffiche(session, n, anonyme));
        }
        h.gagnant = g.toString();

        // Cumul de la session, puis sauvegarde Room en arrière-plan
        session.enregistrerManche(partie.getJoueurs(), gagnants, carte != null ? carte.getId() : 0);
        AppDatabase.dbExecutor.execute(() -> db.partieHistoriqueDao().insert(h));
        return gagnants;
    }

    /** Joueurs ayant le meilleur score de la manche (plusieurs en cas d'égalité). */
    public static List<String> meilleursScores(List<Joueur> classement) {
        List<String> res = new ArrayList<>();
        if (classement.isEmpty()) return res;
        int max = Integer.MIN_VALUE;
        for (Joueur j : classement) max = Math.max(max, j.getScore());
        for (Joueur j : classement) if (j.getScore() == max) res.add(j.getNom());
        return res;
    }

    private static int numero(Session s, Joueur j) {
        Session.JoueurSession js = s.trouver(j.getNom());
        return js != null ? js.numero : 999;
    }

    private static String nomAffiche(Session s, String nom, boolean anonyme) {
        return anonyme ? s.pseudo(nom) : nom;
    }

    public static String libelleMode(String nomMode) {
        if ("ModeMystereEtMauvaisDoc".equals(nomMode)) return "Mystère & Mauvais Docteur";
        if ("ModeMystere".equals(nomMode)) return "Mystère";
        return nomMode;
    }

    public static String libelleCamp(String resultat) {
        if (resultat == null) return "";
        switch (resultat) {
            case "doc_mystere":                return "Doc Mystère";
            case "mauvais_doc":                return "Mauvais Docteur";
            case "doc_mystere_et_mauvais_doc": return "Doc Mystère + Mauvais Docteur";
            case "medecins":                   return "Bons Docteurs";
            default:                           return resultat;
        }
    }

    // ===================================================
    // EXPORT CSV
    // ===================================================

    /** Construit le CSV (à appeler hors du thread principal). */
    public String construireCsv() {
        return construireCsv(db.partieHistoriqueDao().getAllSync());
    }

    public static String construireCsv(List<PartieHistoriqueEntity> parties) {
        SimpleDateFormat fDate  = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
        SimpleDateFormat fHeure = new SimpleDateFormat("HH:mm", Locale.FRANCE);

        int maxJoueurs = 0;
        for (PartieHistoriqueEntity p : parties) maxJoueurs = Math.max(maxJoueurs, p.nbJoueurs);

        StringBuilder sb = new StringBuilder();
        sb.append('﻿'); // BOM : Excel ouvre correctement les accents
        List<String> entetes = new ArrayList<>();
        String[] base = {"N°", "Session", "Manche", "Date", "Heure de début", "Durée (min)",
                "Durée (s)", "Chapitre", "Diagnostic", "Mode", "Nombre de joueurs",
                "Joueurs", "Scores", "Gagnant (meilleur score)", "Camp gagnant", "Anonymisé"};
        for (String e : base) entetes.add(e);
        for (int i = 1; i <= maxJoueurs; i++) {
            entetes.add("Joueur " + i);
            entetes.add("Score " + i);
        }
        ligne(sb, entetes);

        int n = 1;
        for (PartieHistoriqueEntity p : parties) {
            List<String> c = new ArrayList<>();
            Date d = new Date(p.dateDebut);
            c.add(String.valueOf(n++));
            c.add(new SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE).format(new Date(p.sessionId)));
            c.add(String.valueOf(p.numeroManche));
            c.add(fDate.format(d));
            c.add(fHeure.format(d));
            c.add(String.valueOf(Math.round(p.dureeSecondes / 60.0)));
            c.add(String.valueOf(p.dureeSecondes));
            c.add(nn(p.chapitre));
            c.add(nn(p.diagnostic));
            c.add(nn(p.mode));
            c.add(String.valueOf(p.nbJoueurs));
            c.add(nn(p.joueurs));
            c.add(nn(p.scores));
            c.add(nn(p.gagnant));
            c.add(nn(p.campGagnant));
            c.add(p.anonymise ? "oui" : "non");

            String[] js = nn(p.joueurs).isEmpty() ? new String[0] : p.joueurs.split("\\s*\\|\\s*");
            String[] ss = nn(p.scores).isEmpty() ? new String[0] : p.scores.split("\\s*\\|\\s*");
            for (int i = 0; i < maxJoueurs; i++) {
                c.add(i < js.length ? js[i] : "");
                c.add(i < ss.length ? ss[i] : "");
            }
            ligne(sb, c);
        }
        return sb.toString();
    }

    private static void ligne(StringBuilder sb, List<String> cellules) {
        for (int i = 0; i < cellules.size(); i++) {
            if (i > 0) sb.append(';');
            sb.append(echapper(cellules.get(i)));
        }
        sb.append("\r\n");
    }

    private static String echapper(String v) {
        if (v == null) return "";
        if (v.contains(";") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    private static String nn(String s) { return s == null ? "" : s; }
}
