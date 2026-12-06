package com.example.docmystere.ui.common;

import android.app.Dialog;
import android.content.Context;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.docmystere.R;

/** Dialogue de confirmation au style DocMystère (réutilise dialog_confirmer_suppression). */
public final class Dialogues {

    private Dialogues() {}

    public static void confirmer(Context ctx, String titre, String message,
                                 String libelleOk, Runnable siOk) {
        confirmer(ctx, titre, message, libelleOk, R.drawable.ic_role_mauvais, siOk);
    }

    public static void confirmer(Context ctx, String titre, String message,
                                 String libelleOk, int icone, Runnable siOk) {
        Dialog d = new Dialog(ctx);
        d.setContentView(R.layout.dialog_confirmer_suppression);
        if (d.getWindow() != null) {
            d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            d.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        ((TextView) d.findViewById(R.id.tv_titre_suppression)).setText(titre);
        ((TextView) d.findViewById(R.id.tv_message_suppression)).setText(message);
        ((TextView) d.findViewById(R.id.btn_confirmer_suppression)).setText(libelleOk);
        ((ImageView) d.findViewById(R.id.iv_icone_dialogue)).setImageResource(icone);
        d.findViewById(R.id.btn_annuler_suppression).setOnClickListener(v -> d.dismiss());
        d.findViewById(R.id.btn_confirmer_suppression).setOnClickListener(v -> {
            d.dismiss();
            siOk.run();
        });
        d.show();
        Anim.popIn(d.findViewById(R.id.iv_icone_dialogue), 80);
    }
}
