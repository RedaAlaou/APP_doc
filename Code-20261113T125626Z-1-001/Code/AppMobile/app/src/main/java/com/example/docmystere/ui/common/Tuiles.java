package com.example.docmystere.ui.common;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;

/** Fonds colorés « sticker » (relief sous la tuile) pour les grilles de branches / spécialités. */
public final class Tuiles {

    /** Palette des tuiles, dans l'ordre d'affichage. */
    public static final int[] COULEURS = {
            0xFF1B7F7A, 0xFFEC6A5C, 0xFF5B3FA8, 0xFFE8912F,
            0xFF2E9E6E, 0xFF3B8FD0, 0xFFC24B3F, 0xFF125C58
    };

    private Tuiles() {}

    public static Drawable fond(Context ctx, int couleur, float rayonDp) {
        float d = ctx.getResources().getDisplayMetrics().density;
        float r = rayonDp * d;

        GradientDrawable ombre = new GradientDrawable();
        ombre.setColor(assombrir(couleur));
        ombre.setCornerRadius(r);

        GradientDrawable face = new GradientDrawable();
        face.setColor(couleur);
        face.setCornerRadius(r);

        LayerDrawable couches = new LayerDrawable(new Drawable[]{ombre, face});
        int relief = (int) (5 * d);
        couches.setLayerInset(0, 0, relief, 0, 0);
        couches.setLayerInset(1, 0, 0, 0, relief);
        return new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), couches, null);
    }

    public static int assombrir(int c) {
        return Color.rgb((int) (Color.red(c) * 0.72f),
                (int) (Color.green(c) * 0.72f),
                (int) (Color.blue(c) * 0.72f));
    }
}
