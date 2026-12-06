package com.example.docmystere.ui.configuration;

import android.app.Dialog;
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
 * Adapter pour la liste des joueurs ajoutés (grille 2 colonnes).
 * Affiche avatar + nom.
 * Clic long → dialog personnalisé vert/blanc de confirmation suppression.
 */
public class JoueurAdapter extends RecyclerView.Adapter<JoueurAdapter.ViewHolder> {

    private static final int[] COULEURS = {
            0xFFF08080,
            0xFF2ECC9A,
            0xFFF5CBA7,
            0xFFBB8FCE,
            0xFF85C1E9,
            0xFF82E0AA,
            0xFFFF9F43,
            0xFFFD79A8,
    };

    public interface OnJoueurSupprimer {
        void onSupprimer(int position);
    }

    private final List<Joueur>      joueurs;
    private final OnJoueurSupprimer listener;

    public JoueurAdapter(List<Joueur> joueurs, OnJoueurSupprimer listener) {
        this.joueurs  = joueurs;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_joueur, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Joueur joueur = joueurs.get(position);
        int couleur   = com.example.docmystere.ui.common.Avatars.couleur(joueur.getNom());

        holder.tvNom.setText(joueur.getNom());
        holder.cardView.setCardBackgroundColor(couleur);

        // Charger l'avatar
        if (joueur.getAvatar() != null) {
            int resId = holder.itemView.getContext().getResources().getIdentifier(
                    joueur.getAvatar().getImageRes(), "drawable",
                    holder.itemView.getContext().getPackageName()
            );
            if (resId != 0) holder.ivAvatar.setImageResource(resId);
        }

        // Clic long → dialog personnalisé vert/blanc
        holder.itemView.setOnLongClickListener(v -> {
            int adapterPosition = holder.getBindingAdapterPosition();
            if (adapterPosition == RecyclerView.NO_POSITION) return true;

            Dialog dialog = new Dialog(holder.itemView.getContext());
            dialog.setContentView(R.layout.dialog_confirmer_suppression);
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            // Afficher le nom du joueur dans le message
            ((TextView) dialog.findViewById(R.id.tv_titre_suppression))
                    .setText("Retirer " + joueur.getNom() + " ?");
            TextView tvMessage = dialog.findViewById(R.id.tv_message_suppression);
            tvMessage.setText("Son score cumulé de la session sera oublié.");

            // Bouton annuler
            dialog.findViewById(R.id.btn_annuler_suppression)
                    .setOnClickListener(btn -> dialog.dismiss());

            // Bouton confirmer suppression
            dialog.findViewById(R.id.btn_confirmer_suppression)
                    .setOnClickListener(btn -> {
                        listener.onSupprimer(adapterPosition);
                        dialog.dismiss();
                    });

            dialog.show();
            return true;
        });
    }

    @Override
    public int getItemCount() { return joueurs.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        androidx.cardview.widget.CardView cardView;
        ImageView ivAvatar;
        TextView  tvNom;

        ViewHolder(View v) {
            super(v);
            cardView = v.findViewById(R.id.card_joueur);
            ivAvatar = v.findViewById(R.id.iv_joueur_avatar);
            tvNom    = v.findViewById(R.id.tv_joueur_nom);
        }
    }
}