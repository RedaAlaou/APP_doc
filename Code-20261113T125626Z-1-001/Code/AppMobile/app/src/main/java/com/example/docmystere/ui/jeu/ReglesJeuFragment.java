package com.example.docmystere.ui.jeu;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.docmystere.R;
import com.docmystere.databinding.FragmentReglesJeuBinding;
import com.example.docmystere.ui.MainActivity;

import java.util.Locale;

public class ReglesJeuFragment extends Fragment {

    private FragmentReglesJeuBinding binding;
    private TextToSpeech             tts;
    private boolean                  ttsDisponible = false;

    private static final String REGLES_FR =
            "Mode Mystère Diagnostique. " +
                    "Objectif : Les Médecins doivent identifier le diagnostic caché " +
                    "en posant des questions cliniques. " +
                    "Le Doc Mystère connaît le vrai diagnostic et doit se fondre dans la masse. " +
                    "Le Mauvais Docteur possède un faux diagnostic et tente d'induire les autres en erreur. " +
                    "Déroulement. " +
                    "Première étape : Attribution secrète des rôles. " +
                    "Deuxième étape : Phase de questions cliniques. " +
                    "Chaque joueur pose une question médicale à un autre joueur. " +
                    "Troisième étape : Questions bonus optionnelles. " +
                    "Quatrième étape : Phase de vote. " +
                    "Chaque joueur désigne celui qu'il pense être le Doc Mystère. " +
                    "Cinquième étape : Révélation et calcul des scores. " +
                    "Règles des questions : " +
                    "Les questions doivent être d'ordre médical. " +
                    "Il est interdit de demander directement si quelqu'un est le Doc Mystère. " +
                    "Il est interdit de montrer sa carte ou de révéler son rôle. " +
                    "Conditions de victoire. " +
                    "Les Médecins gagnent si le joueur éliminé au vote est le Doc Mystère. " +
                    "Le Doc Mystère gagne s'il n'est pas éliminé. " +
                    "Le Mauvais Docteur gagne si les Médecins l'éliminent à la place du Doc Mystère. " +
                    "Système de points. " +
                    "Médecin qui vote l'imposteur ou le Mauvais Docteur : cinq points. " +
                    "Médecin qui vote un autre bon Médecin : zéro point. " +
                    "Doc Mystère qui survit un tour : cinq points. " +
                    "Mauvais Docteur qui survit un tour : cinq points. " +
                    "Bonne chance à tous !";

    private static final String REGLES_EN =
            "Mystery Diagnostic Mode. " +
                    "Objective: Doctors must identify the hidden diagnosis by asking clinical questions. " +
                    "The Mystery Doc knows the real diagnosis and must blend in. " +
                    "The Bad Doctor has a fake diagnosis and tries to mislead the others. " +
                    "How to play. " +
                    "Step one: Secret role assignment. " +
                    "Step two: Clinical question phase. Each player asks a medical question. " +
                    "Step three: Optional bonus questions. " +
                    "Step four: Voting phase. Each player votes for the Mystery Doc. " +
                    "Step five: Revelation and score calculation. " +
                    "Question rules: Questions must be medical in nature. " +
                    "Asking directly if someone is the Mystery Doc is forbidden. " +
                    "Showing your card or revealing your role is forbidden. " +
                    "Victory conditions. " +
                    "Doctors win if the eliminated player is the Mystery Doc. " +
                    "The Mystery Doc wins if they are not eliminated. " +
                    "The Bad Doctor wins if Doctors eliminate them instead of the real Mystery Doc. " +
                    "Scoring: " +
                    "Doctor votes the impostor or Bad Doctor: five points. " +
                    "Doctor votes another good Doctor: zero points. " +
                    "Mystery Doc survives a round: five points. " +
                    "Bad Doctor survives a round: five points. " +
                    "Good luck everyone!";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentReglesJeuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tts = new TextToSpeech(requireContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                ttsDisponible = true;
                tts.setLanguage(Locale.FRENCH);
            }
        });

        construireEtapes();

        // ✅ ImageButton — même style que carte pathologie
        binding.btnAudioLangue.setOnClickListener(v -> afficherDialogLangue());

        binding.btnCommencer.setOnClickListener(v -> {
            arreterAudio();
            ((MainActivity) requireActivity())
                    .replaceFragment(new AttributionRoleFragment(), false);
        });
    }

    private void afficherDialogLangue() {
        if (!isAdded()) return;

        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dpToPx(24), dpToPx(24), dpToPx(24), dpToPx(24));
        GradientDrawable bgDialog = new GradientDrawable();
        bgDialog.setColor(Color.parseColor("#FFFBF2"));
        bgDialog.setCornerRadius(dpToPx(20));
        bgDialog.setStroke(dpToPx(1), Color.parseColor("#DCCAA2"));
        container.setBackground(bgDialog);

        TextView titre = new TextView(requireContext());
        titre.setText(getString(R.string.regles_audio_dialog_titre));
        titre.setTextColor(Color.parseColor("#1B7F7A"));
        titre.setTextSize(15f);
        titre.setTypeface(null, Typeface.BOLD);
        titre.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titreParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titreParams.setMargins(0, 0, 0, dpToPx(20));
        titre.setLayoutParams(titreParams);
        container.addView(titre);

        LinearLayout btnFr = creerBoutonLangue(getString(R.string.regles_audio_fr), "#2E9E6E");
        btnFr.setOnClickListener(v -> {
            dialog.dismiss();
            lireRegles(Locale.FRENCH, REGLES_FR);
        });
        LinearLayout.LayoutParams pFr = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(52));
        pFr.setMargins(0, 0, 0, dpToPx(12));
        btnFr.setLayoutParams(pFr);
        container.addView(btnFr);

        LinearLayout btnEn = creerBoutonLangue(getString(R.string.regles_audio_en), "#5B3FA8");
        btnEn.setOnClickListener(v -> {
            dialog.dismiss();
            lireRegles(Locale.ENGLISH, REGLES_EN);
        });
        btnEn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(52)));
        container.addView(btnEn);

        dialog.setContentView(container);
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams p = dialog.getWindow().getAttributes();
            p.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.85f);
            dialog.getWindow().setAttributes(p);
        }
        dialog.show();
    }

    private LinearLayout creerBoutonLangue(String texte, String couleur) {
        LinearLayout btn = new LinearLayout(requireContext());
        btn.setOrientation(LinearLayout.HORIZONTAL);
        btn.setGravity(Gravity.CENTER);
        btn.setClickable(true);
        btn.setFocusable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#FFFBF2"));
        bg.setCornerRadius(dpToPx(14));
        bg.setStroke(dpToPx(2), Color.parseColor(couleur));
        btn.setBackground(bg);
        TextView tv = new TextView(requireContext());
        tv.setText(texte);
        tv.setTextColor(Color.parseColor("#24244A"));
        tv.setTextSize(15f);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setGravity(Gravity.CENTER);
        btn.addView(tv);
        return btn;
    }

    private void construireEtapes() {
        String[][] etapes = {
                {"1", "Attribution secrète des rôles",
                        "Chaque joueur consulte son rôle et son diagnostic en privé."},
                {"2", "Phase de questions cliniques",
                        "Chaque joueur pose une question médicale à un autre joueur désigné."},
                {"3", "Questions bonus (optionnel)",
                        "Des questions supplémentaires peuvent être posées pour affiner les indices."},
                {"4", "Phase de vote",
                        "Chaque joueur vote pour celui qu'il pense être le Doc Mystère."},
                {"5", "Révélation et scores",
                        "Le Doc Mystère est dévoilé et les scores sont calculés selon le vote."}
        };

        LinearLayout container = binding.llEtapes;
        container.removeAllViews();

        for (String[] etape : etapes) {
            LinearLayout ligne = new LinearLayout(requireContext());
            ligne.setOrientation(LinearLayout.HORIZONTAL);
            ligne.setGravity(android.view.Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dpToPx(12));
            ligne.setLayoutParams(lp);

            TextView tvNum = new TextView(requireContext());
            int sz = dpToPx(28);
            LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(sz, sz);
            np.setMarginEnd(dpToPx(12));
            tvNum.setLayoutParams(np);
            tvNum.setText(etape[0]);
            tvNum.setTextColor(Color.parseColor("#FFFFFF"));
            tvNum.setTextSize(13f);
            tvNum.setTypeface(null, Typeface.BOLD);
            tvNum.setGravity(android.view.Gravity.CENTER);
            GradientDrawable c = new GradientDrawable();
            c.setShape(GradientDrawable.OVAL);
            c.setColor(Color.parseColor("#1B7F7A"));
            tvNum.setBackground(c);
            ligne.addView(tvNum);

            LinearLayout col = new LinearLayout(requireContext());
            col.setOrientation(LinearLayout.VERTICAL);
            col.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvT = new TextView(requireContext());
            tvT.setText(etape[1]);
            tvT.setTextColor(Color.parseColor("#24244A"));
            tvT.setTextSize(14f);
            tvT.setTypeface(null, Typeface.BOLD);

            TextView tvD = new TextView(requireContext());
            tvD.setText(etape[2]);
            tvD.setTextColor(Color.parseColor("#5A5A7A"));
            tvD.setTextSize(12f);

            col.addView(tvT);
            col.addView(tvD);
            ligne.addView(col);
            container.addView(ligne);
        }
    }

    private void lireRegles(Locale locale, String texte) {
        if (!ttsDisponible || tts == null) return;
        arreterAudio();
        tts.setLanguage(locale);
        tts.speak(texte, TextToSpeech.QUEUE_FLUSH, null, "regles");
    }

    private void arreterAudio() {
        if (tts != null && tts.isSpeaking()) tts.stop();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        arreterAudio();
        if (tts != null) { tts.shutdown(); tts = null; }
        binding = null;
    }
}