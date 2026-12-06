package com.example.docmystere.ui.configuration;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.docmystere.R;
import com.example.docmystere.data.local.entity.AvatarEntity;

import java.util.List;

/**
 * Adapter pour la grille des avatars dans le dialog d'ajout joueur.
 * Cercles colorés avec image du médecin.
 * Avatar sélectionné → cercle teal visible autour.
 */
public class AvatarAdapter extends RecyclerView.Adapter<AvatarAdapter.ViewHolder> {

    public interface OnAvatarClick { void onClick(AvatarEntity avatar); }

    private final List<AvatarEntity> avatars;
    private final OnAvatarClick listener;
    private int selectedPosition = -1;

    public AvatarAdapter(List<AvatarEntity> avatars, OnAvatarClick listener) {
        this.avatars  = avatars;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_avatar, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AvatarEntity avatar = avatars.get(position);

        // Charger l'image depuis res/drawable (avatar_1, avatar_2, ...)
        int resId = holder.itemView.getContext().getResources().getIdentifier(
                avatar.imageRes, "drawable",
                holder.itemView.getContext().getPackageName()
        );
        if (resId != 0) {
            holder.ivAvatar.setImageResource(resId);
        }

        // Afficher ou masquer le cercle de sélection
        holder.vSelection.setVisibility(
                position == selectedPosition ? View.VISIBLE : View.GONE
        );

        holder.itemView.setOnClickListener(v -> {
            int adapterPosition = holder.getBindingAdapterPosition();
            if (adapterPosition == RecyclerView.NO_POSITION) return;

            int old = selectedPosition;
            selectedPosition = adapterPosition;

            // Rafraîchir l'ancien et le nouveau sélectionné
            if (old != -1) notifyItemChanged(old);
            notifyItemChanged(adapterPosition);

            listener.onClick(avatars.get(adapterPosition));
        });
    }

    @Override
    public int getItemCount() { return avatars.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        View vSelection;

        ViewHolder(View v) {
            super(v);
            ivAvatar   = v.findViewById(R.id.iv_avatar);
            vSelection = v.findViewById(R.id.v_selection);
        }
    }
}