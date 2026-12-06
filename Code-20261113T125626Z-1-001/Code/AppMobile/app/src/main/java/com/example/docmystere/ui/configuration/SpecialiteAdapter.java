package com.example.docmystere.ui.configuration;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.docmystere.R;
import com.example.docmystere.data.local.entity.SpecialiteEntity;

import java.io.File;
import java.util.List;

public class SpecialiteAdapter extends RecyclerView.Adapter<SpecialiteAdapter.ViewHolder> {

    private static final int[] COULEURS = com.example.docmystere.ui.common.Tuiles.COULEURS;

    public interface OnSpecialiteClick {
        void onClick(SpecialiteEntity specialite);
    }

    private final List<SpecialiteEntity> specialites;
    private final OnSpecialiteClick      listener;

    public SpecialiteAdapter(List<SpecialiteEntity> specialites, OnSpecialiteClick listener) {
        this.specialites = specialites;
        this.listener    = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_specialite, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SpecialiteEntity sp = specialites.get(position);
        int couleur = COULEURS[position % COULEURS.length];

        holder.tvNom.setText(sp.nom);

        holder.itemView.setBackground(com.example.docmystere.ui.common.Tuiles.fond(
                holder.itemView.getContext(), couleur, 24));
        com.example.docmystere.ui.common.Anim.effetAppui(holder.itemView);
        if (holder.getBindingAdapterPosition() < 12 && !holder.itemView.isAttachedToWindow())
            com.example.docmystere.ui.common.Anim.popIn(holder.itemView, 60L * position);
        holder.itemView.setOnClickListener(v -> listener.onClick(sp));

        if (sp.icone != null) {
            Context ctx = holder.itemView.getContext();

            // Fichier local téléchargé lors du sync
            String filename = sp.icone.substring(sp.icone.lastIndexOf('/') + 1);
            File localFile  = new File(ctx.getFilesDir(), "images/" + filename);

            Object source;
            if (localFile.exists()) {
                // ✅ Offline : charger depuis le fichier local
                source = localFile;
            } else {
                // 🌐 Online : charger depuis le réseau
                String host = com.example.docmystere.data.remote.RetrofitClient.hote();
                source         = host + sp.icone;
            }

            Glide.with(ctx)
                    .load(source)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .circleCrop()
                    .into(holder.ivIcone);
        } else {
            holder.ivIcone.setImageResource(R.mipmap.ic_launcher);
        }
    }

    @Override
    public int getItemCount() { return specialites.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView  tvNom;
        ImageView ivIcone;

        ViewHolder(View v) {
            super(v);
            tvNom   = v.findViewById(R.id.tv_specialite_nom);
            ivIcone = v.findViewById(R.id.tv_specialite_icone);
        }
    }
}