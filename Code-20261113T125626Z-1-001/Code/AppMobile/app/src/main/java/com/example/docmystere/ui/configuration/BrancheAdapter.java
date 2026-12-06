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
import com.example.docmystere.data.local.entity.BrancheEntity;

import java.io.File;
import java.util.List;

public class BrancheAdapter extends RecyclerView.Adapter<BrancheAdapter.ViewHolder> {

    private static final int[] COULEURS = com.example.docmystere.ui.common.Tuiles.COULEURS;

    public interface OnBrancheClick {
        void onClick(BrancheEntity branche);
    }

    private final List<BrancheEntity> branches;
    private final OnBrancheClick      listener;

    public BrancheAdapter(List<BrancheEntity> branches, OnBrancheClick listener) {
        this.branches = branches;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_branche, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BrancheEntity branche = branches.get(position);
        int couleur = COULEURS[position % COULEURS.length];

        holder.tvNom.setText(branche.nom);

        holder.itemView.setBackground(com.example.docmystere.ui.common.Tuiles.fond(
                holder.itemView.getContext(), couleur, 28));
        com.example.docmystere.ui.common.Anim.effetAppui(holder.itemView);
        if (holder.getBindingAdapterPosition() < 12 && !holder.itemView.isAttachedToWindow())
            com.example.docmystere.ui.common.Anim.popIn(holder.itemView, 60L * position);

        holder.itemView.setOnClickListener(v -> listener.onClick(branche));

        if (branche.icone != null) {
            Context ctx = holder.itemView.getContext();

            // Fichier local téléchargé lors du sync
            String filename = branche.icone.substring(branche.icone.lastIndexOf('/') + 1);
            File localFile  = new File(ctx.getFilesDir(), "images/" + filename);

            Object source;
            if (localFile.exists()) {
                // ✅ Offline : charger depuis le fichier local
                source = localFile;
            } else {
                // 🌐 Online : charger depuis le réseau
                String host = com.example.docmystere.data.remote.RetrofitClient.hote();
                source         = host + branche.icone;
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
    public int getItemCount() { return branches.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView  tvNom;
        ImageView ivIcone;

        ViewHolder(View itemView) {
            super(itemView);
            tvNom   = itemView.findViewById(R.id.tv_branche_nom);
            ivIcone = itemView.findViewById(R.id.tv_branche_icone);
        }
    }
}