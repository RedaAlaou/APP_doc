package com.example.docmystere.ui.jeu;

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
 * Adapter grille de vote.
 * Avatar circulaire + nom + croix rouge si sélectionné (comme les maquettes).
 */
public class VoteAdapter extends RecyclerView.Adapter<VoteAdapter.ViewHolder> {

    public interface OnJoueurVote { void onVote(Joueur joueur); }

    private final List<Joueur> joueurs;
    private final OnJoueurVote listener;
    private int selectedPosition = -1;

    public VoteAdapter(List<Joueur> joueurs, OnJoueurVote listener) {
        this.joueurs  = joueurs;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vote_joueur, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Joueur joueur = joueurs.get(position);

        holder.tvNom.setText(joueur.getNom());

        // Avatar
        if (joueur.getAvatar() != null) {
            int resId = holder.itemView.getContext().getResources().getIdentifier(
                    joueur.getAvatar().getImageRes(), "drawable",
                    holder.itemView.getContext().getPackageName()
            );
            if (resId != 0) holder.ivAvatar.setImageResource(resId);
        }

        holder.ivAvatar.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                com.example.docmystere.ui.common.Avatars.couleur(joueur.getNom())));

        // Croix rouge + agrandissement si sélectionné
        boolean choisi = position == selectedPosition;
        holder.ivCroix.setVisibility(choisi ? View.VISIBLE : View.GONE);
        holder.itemView.animate().scaleX(choisi ? 1.1f : 1f).scaleY(choisi ? 1.1f : 1f)
                .setDuration(180).start();
        holder.itemView.setAlpha(selectedPosition < 0 || choisi ? 1f : 0.55f);

        holder.itemView.setOnClickListener(v -> {

            int adapterPosition = holder.getAdapterPosition();

            if (adapterPosition == RecyclerView.NO_POSITION) {
                return;
            }

            selectedPosition = adapterPosition;
            // Toutes les cases changent : la choisie grossit, les autres s'estompent
            notifyItemRangeChanged(0, getItemCount());

            listener.onVote(joueurs.get(adapterPosition));
        });
    }

    @Override
    public int getItemCount() { return joueurs.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView ivCroix;
        TextView  tvNom;

        ViewHolder(View v) {
            super(v);
            ivAvatar = v.findViewById(R.id.iv_vote_avatar);
            ivCroix  = v.findViewById(R.id.iv_vote_croix);
            tvNom    = v.findViewById(R.id.tv_vote_nom);
        }
    }
}
