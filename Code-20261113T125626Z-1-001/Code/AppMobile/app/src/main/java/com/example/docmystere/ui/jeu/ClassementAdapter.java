package com.example.docmystere.ui.jeu;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.docmystere.R;
import com.example.docmystere.model.Avatar;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.Session;
import com.example.docmystere.ui.common.Anim;
import com.example.docmystere.ui.common.Avatars;

import java.util.ArrayList;
import java.util.List;

/**
 * Classement : soit celui de la manche (score de la partie), soit celui
 * de la session (championnat, scores cumulés). Médailles pour le podium,
 * couronne sur le premier. Le rôle n'est jamais affiché.
 */
public class ClassementAdapter extends RecyclerView.Adapter<ClassementAdapter.ViewHolder> {

    /** Une ligne du tableau, indépendante de la source. */
    public static class Ligne {
        final String nom;
        final Avatar avatar;
        final int    score;
        final String detail;

        Ligne(String nom, Avatar avatar, int score, String detail) {
            this.nom = nom;
            this.avatar = avatar;
            this.score = score;
            this.detail = detail;
        }
    }

    private final List<Ligne> lignes = new ArrayList<>();
    private int animerJusqua = 0;

    public ClassementAdapter() {}

    /** Compatibilité : classement de la manche. */
    public ClassementAdapter(List<Joueur> joueurs) {
        setManche(joueurs);
    }

    public void setManche(List<Joueur> joueurs) {
        lignes.clear();
        for (Joueur j : joueurs) lignes.add(new Ligne(j.getNom(), j.getAvatar(), j.getScore(), null));
        rafraichir();
    }

    public void setChampionnat(List<Session.JoueurSession> joueurs) {
        lignes.clear();
        for (Session.JoueurSession j : joueurs) {
            String detail = j.victoires + (j.victoires > 1 ? " victoires · " : " victoire · ")
                    + j.manches + (j.manches > 1 ? " manches" : " manche");
            lignes.add(new Ligne(j.nom, j.avatar(), j.scoreCumule, detail));
        }
        rafraichir();
    }

    private void rafraichir() {
        animerJusqua = lignes.size();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_classement, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Ligne l = lignes.get(position);

        // Rang avec égalités : même score = même rang
        int rang = position + 1;
        while (rang > 1 && lignes.get(rang - 2).score == l.score) rang--;

        h.tvRang.setText(String.valueOf(rang));
        int couleurRang;
        switch (rang) {
            case 1:  couleurRang = R.color.medal_or; break;
            case 2:  couleurRang = R.color.medal_argent; break;
            case 3:  couleurRang = R.color.medal_bronze; break;
            default: couleurRang = R.color.dm_ink_faint; break;
        }
        h.tvRang.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(h.itemView.getContext(), couleurRang)));
        h.ivCouronne.setVisibility(rang == 1 && l.score > 0 ? View.VISIBLE : View.GONE);

        h.tvNom.setText(l.nom);
        h.tvPoints.setVisibility(l.detail != null ? View.VISIBLE : View.GONE);
        h.tvPoints.setText(l.detail);
        h.tvScore.setText(l.score + " pts");

        int id = Avatars.resId(h.itemView.getContext(), l.avatar);
        h.ivAvatar.setImageResource(id != 0 ? id : R.drawable.ic_logo_docmystere);
        h.ivAvatar.setBackgroundTintList(ColorStateList.valueOf(Avatars.couleur(l.nom)));

        if (position < animerJusqua) {
            Anim.slideUp(h.itemView, 80L * position);
            if (rang == 1) Anim.popIn(h.ivCouronne, 80L * position + 300);
            if (position == animerJusqua - 1) animerJusqua = 0;
        }
    }

    @Override
    public int getItemCount() { return lignes.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivAvatar, ivCouronne;
        final TextView  tvRang, tvNom, tvScore, tvPoints;

        ViewHolder(View v) {
            super(v);
            ivAvatar   = v.findViewById(R.id.iv_classement_avatar);
            ivCouronne = v.findViewById(R.id.iv_couronne);
            tvRang     = v.findViewById(R.id.tv_rang);
            tvNom      = v.findViewById(R.id.tv_classement_nom);
            tvScore    = v.findViewById(R.id.tv_classement_score);
            tvPoints   = v.findViewById(R.id.tv_classement_points);
        }
    }
}
