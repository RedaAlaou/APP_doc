package com.example.docmystere.ui.jeu;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.docmystere.R;
import com.example.docmystere.data.local.entity.ChoixReponseEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter RecyclerView pour afficher les choix de réponse d'une question QCM.
 *
 * Gère 5 états visuels par item — style sombre assorti à l'interface :
 *   NORMAL        → fond sombre #1a1a2e avec bordure dorée
 *   SELECTIONNE   → fond bleu sombre
 *   CORRECT       → fond vert sombre — bonne réponse sélectionnée
 *   MAUVAIS       → fond rouge sombre — mauvaise réponse sélectionnée
 *   CORRECT_MANQUE→ fond vert sombre — bonne réponse non sélectionnée (correction)
 *
 * Feedback immédiat : l'état change dès le clic, sans bouton "Valider".
 */
public class ChoixReponseAdapter extends RecyclerView.Adapter<ChoixReponseAdapter.ViewHolder> {

    // -------------------------------------------------------
    // Enum des états visuels
    // -------------------------------------------------------

    /** États possibles d'un item de choix */
    public enum Etat {
        NORMAL,          // Pas encore cliqué
        SELECTIONNE,     // Sélectionné (double réponse — avant le 2ème clic)
        CORRECT,         // Bonne réponse cliquée → vert
        MAUVAIS,         // Mauvaise réponse cliquée → rouge
        CORRECT_MANQUE   // Bonne réponse non cliquée → vert clair (correction)
    }

    // -------------------------------------------------------
    // Interface de callback
    // -------------------------------------------------------

    /** Callback déclenché au clic sur un choix */
    public interface OnChoixClick {
        void onClick(ChoixReponseEntity choix, int position);
    }

    // -------------------------------------------------------
    // Attributs
    // -------------------------------------------------------

    /** Lettres affichées devant chaque choix */
    private static final String[] LETTRES = {"A", "B", "C", "D", "E"};

    private final List<ChoixReponseEntity> choix;
    private final List<Etat>    etats;
    private final List<Boolean> cliquables;
    private OnChoixClick listener;

    // -------------------------------------------------------
    // Constructeur
    // -------------------------------------------------------

    public ChoixReponseAdapter(List<ChoixReponseEntity> choix) {
        this.choix      = choix;
        this.etats      = new ArrayList<>();
        this.cliquables = new ArrayList<>();

        // Initialiser tous les items à NORMAL et cliquables
        for (int i = 0; i < choix.size(); i++) {
            etats.add(Etat.NORMAL);
            cliquables.add(true);
        }
    }

    // -------------------------------------------------------
    // Setters publics
    // -------------------------------------------------------

    /** Définit le listener de clic */
    public void setListener(OnChoixClick listener) {
        this.listener = listener;
    }

    /** Change l'état visuel d'un item et notifie le RecyclerView */
    public void setEtat(int position, Etat etat) {
        if (position >= 0 && position < etats.size()) {
            etats.set(position, etat);
            notifyItemChanged(position);
        }
    }

    /** Retourne l'état actuel d'un item */
    public Etat getEtat(int position) {
        if (position >= 0 && position < etats.size()) {
            return etats.get(position);
        }
        return Etat.NORMAL;
    }

    /** Active ou désactive le clic sur un item spécifique */
    public void setCliquable(int position, boolean cliquable) {
        if (position >= 0 && position < cliquables.size()) {
            cliquables.set(position, cliquable);
        }
    }

    /** Désactive le clic sur tous les items */
    public void setTousNonCliquables() {
        for (int i = 0; i < cliquables.size(); i++) {
            cliquables.set(i, false);
        }
    }

    // -------------------------------------------------------
    // RecyclerView.Adapter
    // -------------------------------------------------------

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_choix_reponse, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChoixReponseEntity cr   = choix.get(position);
        Etat               etat = etats.get(position);

        // Lettre (A, B, C, D...)
        holder.tvLettre.setText(position < LETTRES.length ? LETTRES[position] : "?");

        // Texte du choix
        holder.tvTexte.setText(cr.texte);

        // Couleurs selon l'état — style sombre
        int     bgItem, bgLettre, txtLettre, borderColor;
        String  symbole  = "";
        boolean showEtat = false;

        switch (etat) {
            case SELECTIONNE:
                // Bleu sombre — sélectionné avant validation
                bgItem      = Color.parseColor("#1a2a4a");
                bgLettre    = Color.parseColor("#3498DB");
                txtLettre   = Color.WHITE;
                borderColor = Color.parseColor("#3498DB");
                break;

            case CORRECT:
                // Vert sombre — bonne réponse cliquée
                bgItem      = Color.parseColor("#1a3a2a");
                bgLettre    = Color.parseColor("#2ECC9A");
                txtLettre   = Color.WHITE;
                borderColor = Color.parseColor("#2ECC9A");
                symbole     = "✓";
                showEtat    = true;
                break;

            case MAUVAIS:
                // Rouge sombre — mauvaise réponse cliquée
                bgItem      = Color.parseColor("#3a1a1a");
                bgLettre    = Color.parseColor("#E74C3C");
                txtLettre   = Color.WHITE;
                borderColor = Color.parseColor("#E74C3C");
                symbole     = "✗";
                showEtat    = true;
                break;

            case CORRECT_MANQUE:
                // Vert sombre — bonne réponse non cliquée (correction)
                bgItem      = Color.parseColor("#1a3a2a");
                bgLettre    = Color.parseColor("#2ECC9A");
                txtLettre   = Color.WHITE;
                borderColor = Color.parseColor("#2ECC9A");
                symbole     = "✓";
                showEtat    = true;
                break;

            default: // NORMAL
                // Fond sombre avec bordure dorée
                bgItem      = Color.parseColor("#1a1a2e");
                bgLettre    = Color.parseColor("#2a2a4a");
                txtLettre   = Color.parseColor("#F4A622");
                borderColor = Color.parseColor("#F4A622");
                break;
        }

        // Fond de l'item avec coins arrondis + bordure colorée
        GradientDrawable bgDrawable = new GradientDrawable();
        bgDrawable.setColor(bgItem);
        bgDrawable.setCornerRadius(28f);
        bgDrawable.setStroke(3, borderColor);
        holder.itemView.setBackground(bgDrawable);

        // Fond arrondi de la lettre
        GradientDrawable cercle = new GradientDrawable();
        cercle.setShape(GradientDrawable.OVAL);
        cercle.setColor(bgLettre);
        holder.tvLettre.setBackground(cercle);
        holder.tvLettre.setTextColor(txtLettre);

        // Symbole d'état (✓ / ✗)
        holder.tvEtat.setVisibility(showEtat ? View.VISIBLE : View.GONE);
        holder.tvEtat.setText(symbole);
        holder.tvEtat.setTextColor(
                etat == Etat.MAUVAIS
                        ? Color.parseColor("#E74C3C")
                        : Color.parseColor("#2ECC9A")
        );

        // Clic — désactivé si la question est terminée
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_ID
                    && pos < cliquables.size()
                    && Boolean.TRUE.equals(cliquables.get(pos))
                    && listener != null) {
                listener.onClick(cr, pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return choix.size();
    }

    // -------------------------------------------------------
    // ViewHolder
    // -------------------------------------------------------

    static final class ViewHolder extends RecyclerView.ViewHolder {

        /** Lettre du choix (A, B, C, D) */
        final TextView tvLettre;

        /** Texte du choix de réponse */
        final TextView tvTexte;

        /** Symbole affiché après réponse (✓ ou ✗) */
        final TextView tvEtat;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLettre = itemView.findViewById(R.id.tv_lettre);
            tvTexte  = itemView.findViewById(R.id.tv_texte);
            tvEtat   = itemView.findViewById(R.id.tv_etat);
        }
    }
}