package com.example.docmystere.ui.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Pluie de confettis aux couleurs DocMystère (fin de partie, victoire).
 * Vue transparente à poser par-dessus l'écran : appeler lancer().
 * Elle ne capte pas les clics.
 */
public class ConfettiView extends View {

    private static final int[] COULEURS = {
            0xFF1B7F7A, 0xFFEC6A5C, 0xFFF2B33D, 0xFF5B3FA8, 0xFF6CC3E0, 0xFF2E9E6E
    };
    private static final long DUREE_MS = 5500;

    private static class Piece {
        float x, y, vx, vy, angle, vAngle, w, h;
        int couleur;
        boolean rond;
    }

    private final List<Piece> pieces = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Random random = new Random();
    private long debut = -1;
    private long dernier = -1;

    public ConfettiView(Context c) { super(c); init(); }
    public ConfettiView(Context c, @Nullable AttributeSet a) { super(c, a); init(); }
    public ConfettiView(Context c, @Nullable AttributeSet a, int s) { super(c, a, s); init(); }

    private void init() {
        setClickable(false);
        setFocusable(false);
    }

    /** Lance une nouvelle pluie (attend que la vue soit mesurée si besoin). */
    public void lancer() {
        if (getWidth() == 0) {
            post(this::lancer);
            return;
        }
        float d = getResources().getDisplayMetrics().density;
        pieces.clear();
        for (int i = 0; i < 120; i++) {
            Piece p = new Piece();
            p.x = random.nextFloat() * getWidth();
            p.y = -random.nextFloat() * getHeight() * 0.6f;
            p.vx = (random.nextFloat() - 0.5f) * 90 * d;
            p.vy = (110 + random.nextFloat() * 190) * d;
            p.angle = random.nextFloat() * 360;
            p.vAngle = (random.nextFloat() - 0.5f) * 540;
            p.w = (6 + random.nextFloat() * 6) * d;
            p.h = (10 + random.nextFloat() * 8) * d;
            p.couleur = COULEURS[random.nextInt(COULEURS.length)];
            p.rond = random.nextInt(4) == 0;
            pieces.add(p);
        }
        debut = -1;
        dernier = -1;
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (pieces.isEmpty()) return;

        long maintenant = System.currentTimeMillis();
        if (debut < 0) { debut = maintenant; dernier = maintenant; }
        float dt = Math.min(0.05f, (maintenant - dernier) / 1000f);
        dernier = maintenant;
        long ecoule = maintenant - debut;

        // Fondu dans la dernière seconde
        float alpha = ecoule < DUREE_MS - 1000 ? 1f : Math.max(0f, (DUREE_MS - ecoule) / 1000f);

        for (Piece p : pieces) {
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.angle += p.vAngle * dt;
            p.vx *= 0.995f;

            paint.setColor(p.couleur);
            paint.setAlpha((int) (255 * alpha));
            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.angle);
            if (p.rond) {
                canvas.drawCircle(0, 0, p.w * 0.6f, paint);
            } else {
                // Effet « papier qui tourne » : la largeur oscille
                float largeur = p.w * (float) Math.abs(Math.cos(Math.toRadians(p.angle * 2)));
                rect.set(-largeur / 2, -p.h / 2, largeur / 2, p.h / 2);
                canvas.drawRoundRect(rect, 2, 2, paint);
            }
            canvas.restore();
        }

        if (ecoule < DUREE_MS) {
            postInvalidateOnAnimation();
        } else {
            pieces.clear();
        }
    }
}
