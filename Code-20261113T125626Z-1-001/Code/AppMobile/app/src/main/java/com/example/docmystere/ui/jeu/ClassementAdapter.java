package com.example.docmystere.ui.jeu;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.docmystere.R;
import com.example.docmystere.model.Joueur;

import java.util.List;

/**
 * Adapter classement final.
 * Avatar + nom + score total.
 * Le rôle est caché — on affiche uniquement nom et score.
 * Les lignes alternent entre 2 couleurs sombres avec coins arrondis.
 */
public class ClassementAdapter extends RecyclerView.Adapter<ClassementAdapter.ViewHolder> {

    // Couleurs alternées des lignes
    private static final int COULEUR_LIGNE_PAIRE   = Color.parseColor("#1a1a2e");
    private static final int COULEUR_LIGNE_IMPAIRE = Color.parseColor("#16213e");

    private final List<Joueur> joueurs;

    public ClassementAdapter(List<Joueur> joueurs) {
        this.joueurs = joueurs;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_classement, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Joueur joueur = joueurs.get(position);

        // Alternance avec GradientDrawable pour garder les coins arrondis
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor((position % 2 == 0) ? COULEUR_LIGNE_PAIRE : COULEUR_LIGNE_IMPAIRE);
        drawable.setCornerRadius(60f);
        holder.itemView.setBackground(drawable);

        // Numéro de classement + nom
        holder.tvNom.setText((position + 1) + ". " + joueur.getNom());

        // Cacher le rôle — non affiché dans le classement
        holder.tvPoints.setVisibility(View.GONE);

        // Score total
        holder.tvScore.setText(joueur.getScore() + " pts");

        // Chargement de l'avatar depuis res/drawable
        if (joueur.getAvatar() != null) {
            int resId = holder.itemView.getContext().getResources().getIdentifier(
                    joueur.getAvatar().getImageRes(), "drawable",
                    holder.itemView.getContext().getPackageName()
            );
            if (resId != 0) {
                holder.ivAvatar.setImageResource(resId);
            } else {
                // Fallback si avatar non trouvé
                holder.ivAvatar.setImageResource(R.drawable.ic_logo_docmystere);
            }
        } else {
            // Pas d'avatar — logo par défaut
            holder.ivAvatar.setImageResource(R.drawable.ic_logo_docmystere);
        }
    }

    @Override
    public int getItemCount() { return joueurs.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView  tvNom;
        TextView  tvScore;
        TextView  tvPoints;

        ViewHolder(View v) {
            super(v);
            ivAvatar = v.findViewById(R.id.iv_classement_avatar);
            tvNom    = v.findViewById(R.id.tv_classement_nom);
            tvScore  = v.findViewById(R.id.tv_classement_score);
            tvPoints = v.findViewById(R.id.tv_classement_points);
        }
    }
}