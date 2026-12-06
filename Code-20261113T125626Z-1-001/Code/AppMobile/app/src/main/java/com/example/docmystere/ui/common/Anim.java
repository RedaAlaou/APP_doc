package com.example.docmystere.ui.common;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;

import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

/**
 * Petites animations partagées par tous les écrans pour rendre le jeu « vivant ».
 * Toutes les méthodes sont sûres à appeler plusieurs fois et ne plantent pas
 * si la vue est nulle.
 */
public final class Anim {

    private Anim() {}

    /** Démarre l'animation d'un SVG animé (animated-vector) affiché dans une ImageView. */
    public static void demarrerAvd(ImageView iv) {
        if (iv == null) return;
        Drawable d = iv.getDrawable();
        if (d instanceof Animatable) {
            Animatable a = (Animatable) d;
            if (a.isRunning()) a.stop();
            a.start();
        }
    }

    /** Remplace le SVG animé d'une ImageView puis le démarre. */
    public static void jouerAvd(ImageView iv, int drawableRes) {
        if (iv == null) return;
        iv.setImageResource(drawableRes);
        demarrerAvd(iv);
    }

    /** Apparition « pop » : la vue grossit depuis 85 % avec un léger rebond. */
    public static void popIn(View v, long delai) {
        if (v == null) return;
        v.setAlpha(0f);
        v.setScaleX(0.85f);
        v.setScaleY(0.85f);
        v.animate()
                .alpha(1f).scaleX(1f).scaleY(1f)
                .setStartDelay(delai)
                .setDuration(420)
                .setInterpolator(new OvershootInterpolator(1.6f))
                .start();
    }

    /** Apparition en glissant depuis le bas. */
    public static void slideUp(View v, long delai) {
        if (v == null) return;
        v.setAlpha(0f);
        v.setTranslationY(dp(v, 40));
        v.animate()
                .alpha(1f).translationY(0f)
                .setStartDelay(delai)
                .setDuration(450)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();
    }

    /** Fait apparaître les enfants d'un conteneur les uns après les autres. */
    public static void cascade(ViewGroup parent, long delaiInitial, long pas) {
        if (parent == null) return;
        long d = delaiInitial;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View c = parent.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE) continue;
            slideUp(c, d);
            d += pas;
        }
    }

    /** Respiration continue (bouton principal qui attire l'œil). */
    public static ObjectAnimator respirer(View v) {
        if (v == null) return null;
        // Le bouton grossit au-delà de ses bords : ne pas le rogner
        if (v.getParent() instanceof ViewGroup) {
            ViewGroup p = (ViewGroup) v.getParent();
            p.setClipToPadding(false);
            p.setClipChildren(false);
            if (p.getParent() instanceof ViewGroup) ((ViewGroup) p.getParent()).setClipChildren(false);
        }
        ObjectAnimator a = ObjectAnimator.ofPropertyValuesHolder(v,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.04f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.04f));
        a.setDuration(900);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.setInterpolator(new FastOutSlowInInterpolator());
        a.start();
        return a;
    }

    /** Flottement vertical continu (mascotte, icônes). */
    public static ObjectAnimator flotter(View v, float amplitudeDp, long duree) {
        if (v == null) return null;
        float amp = dp(v, amplitudeDp);
        ObjectAnimator a = ObjectAnimator.ofFloat(v, View.TRANSLATION_Y, -amp, amp);
        a.setDuration(duree);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.setInterpolator(new FastOutSlowInInterpolator());
        a.start();
        return a;
    }

    /** Rotation continue (rayons de soleil derrière le rôle). */
    public static ObjectAnimator tourner(View v, long dureeTour) {
        if (v == null) return null;
        ObjectAnimator a = ObjectAnimator.ofFloat(v, View.ROTATION, 0f, 360f);
        a.setDuration(dureeTour);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setInterpolator(new LinearInterpolator());
        a.start();
        return a;
    }

    /** Secousse horizontale (erreur, mauvais vote). */
    public static void secouer(View v) {
        if (v == null) return;
        float a = dp(v, 10);
        ObjectAnimator s = ObjectAnimator.ofFloat(v, View.TRANSLATION_X, 0, -a, a, -a * 0.6f, a * 0.6f, 0);
        s.setDuration(450);
        s.start();
    }

    /**
     * Retour tactile : le bouton s'enfonce quand on appuie.
     * N'empêche pas le clic normal.
     */
    @SuppressLint("ClickableViewAccessibility")
    public static void effetAppui(View v) {
        if (v == null) return;
        v.setOnTouchListener((view, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(90).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    view.animate().scaleX(1f).scaleY(1f).setDuration(160)
                            .setInterpolator(new OvershootInterpolator(3f)).start();
                    break;
            }
            return false;
        });
    }

    /** Applique effetAppui à plusieurs vues. */
    public static void effetAppui(View... vues) {
        for (View v : vues) effetAppui(v);
    }

    private static float dp(View v, float dp) {
        return dp * v.getResources().getDisplayMetrics().density;
    }
}
