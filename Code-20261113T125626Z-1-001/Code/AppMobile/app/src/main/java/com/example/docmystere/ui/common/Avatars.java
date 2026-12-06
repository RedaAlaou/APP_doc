package com.example.docmystere.ui.common;

import android.content.Context;
import android.widget.ImageView;

import com.docmystere.R;
import com.example.docmystere.model.Avatar;
import com.example.docmystere.model.Joueur;

/**
 * Chargement des avatars (images res/drawable-nodpi/avatar_X.png)
 * et couleurs de fond associées à chaque joueur.
 */
public final class Avatars {

    /** Couleurs pastel des pastilles d'avatar, dans l'esprit de la nouvelle charte. */
    public static final int[] PASTELS = {
            0xFF8FD3C9, 0xFFF4A79B, 0xFFF5D9A8, 0xFFC9B6EC,
            0xFFA9D6F0, 0xFFA8E0BE, 0xFFF7C59F, 0xFFF3B6CF
    };

    private Avatars() {}

    public static int resId(Context ctx, Avatar avatar) {
        if (avatar == null || avatar.getImageRes() == null) return 0;
        return ctx.getResources().getIdentifier(
                avatar.getImageRes(), "drawable", ctx.getPackageName());
    }

    /** Affiche l'avatar du joueur, ou le logo si introuvable. */
    public static void afficher(ImageView iv, Joueur joueur) {
        if (iv == null) return;
        int id = joueur != null ? resId(iv.getContext(), joueur.getAvatar()) : 0;
        iv.setImageResource(id != 0 ? id : R.drawable.ic_logo_docmystere);
    }

    /** Couleur pastel stable pour un nom de joueur. */
    public static int couleur(String nom) {
        int h = nom == null ? 0 : Math.abs(nom.toLowerCase().hashCode());
        return PASTELS[h % PASTELS.length];
    }
}
