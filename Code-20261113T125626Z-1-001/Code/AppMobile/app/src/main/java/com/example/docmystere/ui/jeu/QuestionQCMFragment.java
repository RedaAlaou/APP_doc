package com.example.docmystere.ui.jeu;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.docmystere.R;
import com.docmystere.databinding.FragmentQuestionQcmBinding;
import com.docmystere.databinding.ItemChoixReponseBinding;
import com.example.docmystere.data.local.entity.ChoixReponseEntity;
import com.example.docmystere.model.QuestionAvecChoix;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.viewmodel.QCMViewModel;
import com.github.chrisbanes.photoview.PhotoView;

import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class QuestionQCMFragment extends Fragment {

    private static final String ARG_SPECIALITE_ID  = "specialiteId";
    private static final String ARG_SPECIALITE_NOM = "specialiteNom";
    private static final String ARG_NIVEAU         = "niveau";
    private static final String ARG_AVATAR_RES     = "avatarRes";
    private static final String ARG_NOM_JOUEUR     = "nomJoueur";

    private static final String BASE_URL =
            com.example.docmystere.data.remote.RetrofitClient.BASE_URL + "uploads/questions/";

    private FragmentQuestionQcmBinding binding;
    private ItemChoixReponseBinding    aucuneBinding;
    private QCMViewModel               qcmViewModel;
    private ChoixReponseAdapter        adapter;
    private CountDownTimer             timer;

    private QuestionAvecChoix questionCourante;
    private int     nbBonnesAttendue = 0;
    private boolean modeZeroReponse  = false;

    private final Set<Integer> selectedPositions = new HashSet<>();
    private boolean aucuneSelectionnee = false;
    private boolean modeReveal         = false;

    public static QuestionQCMFragment newInstance(int specialiteId, String specialiteNom,
                                                  int niveau, String avatarRes,
                                                  String nomJoueur) {
        QuestionQCMFragment f = new QuestionQCMFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SPECIALITE_ID,     specialiteId);
        args.putString(ARG_SPECIALITE_NOM, specialiteNom);
        args.putInt(ARG_NIVEAU,            niveau);
        args.putString(ARG_AVATAR_RES,     avatarRes);
        args.putString(ARG_NOM_JOUEUR,     nomJoueur);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentQuestionQcmBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int    specialiteId  = getArguments() != null ? getArguments().getInt(ARG_SPECIALITE_ID) : 0;
        String specialiteNom = getArguments() != null ? getArguments().getString(ARG_SPECIALITE_NOM, "") : "";
        int    niveau        = getArguments() != null ? getArguments().getInt(ARG_NIVEAU, 1) : 1;
        String avatarRes     = getArguments() != null ? getArguments().getString(ARG_AVATAR_RES, "") : "";
        String nomJoueur     = getArguments() != null ? getArguments().getString(ARG_NOM_JOUEUR, "") : "";

        qcmViewModel = new ViewModelProvider(this,
                new ViewModelProvider.AndroidViewModelFactory(requireActivity().getApplication()))
                .get(QCMViewModel.class);

        aucuneBinding = binding.viewAucuneReponse;
        aucuneBinding.tvLettre.setText("—");
        aucuneBinding.tvTexte.setText(getString(R.string.qcm_aucune_reponse));
        aucuneBinding.tvEtat.setVisibility(View.GONE);
        appliquerStyleAucune(ChoixReponseAdapter.Etat.NORMAL);

        aucuneBinding.getRoot().setOnClickListener(v -> {
            if (modeReveal) return;
            aucuneSelectionnee = !aucuneSelectionnee;
            appliquerStyleAucune(aucuneSelectionnee
                    ? ChoixReponseAdapter.Etat.SELECTIONNE
                    : ChoixReponseAdapter.Etat.NORMAL);
            majBtnSuivant();
        });

        qcmViewModel.getQuestionCourante().observe(getViewLifecycleOwner(),
                qac -> { if (qac != null) afficherQuestion(qac, niveau); });

        qcmViewModel.getScoreFinale().observe(getViewLifecycleOwner(), score -> {
            if (score == null) return;
            float noteFinale = qcmViewModel.getScoreNormalise();
            float scoreMax   = qcmViewModel.getScoreMax();
            int   total      = qcmViewModel.getTotal();
            ScoreQCMFragment scoreFragment = ScoreQCMFragment.newInstance(
                    noteFinale, scoreMax, total, niveau,
                    specialiteId, specialiteNom, avatarRes, nomJoueur);
            ((MainActivity) requireActivity()).replaceFragment(scoreFragment, false);
        });

        binding.btnSuivant.setOnClickListener(v -> {
            if (!modeReveal) {
                revelerReponses();
            } else {
                annulerTimer();
                binding.tvFeedback.setVisibility(View.GONE);
                qcmViewModel.suivant();
            }
        });

        // Aucune question pour cette spécialité / ce niveau → retour au choix du niveau
        qcmViewModel.getAucuneQuestion().observe(getViewLifecycleOwner(), vide -> {
            if (!Boolean.TRUE.equals(vide) || !isAdded()) return;
            android.widget.Toast.makeText(requireContext(),
                    "Aucune question disponible pour ce niveau. Choisissez-en un autre.",
                    android.widget.Toast.LENGTH_LONG).show();
            ((MainActivity) requireActivity()).replaceFragment(
                    ChoixNiveauQCMFragment.newInstance(specialiteId, specialiteNom), false);
        });

        // Ne pas recharger si l'écran est simplement recréé (sinon le score repart à 0)
        if (!qcmViewModel.estCharge()) {
            qcmViewModel.charger(specialiteId, niveau);
        }
    }

    // ──────────────────────────────────────────────────────────
    // Affichage d'une question
    // ──────────────────────────────────────────────────────────
    private void afficherQuestion(QuestionAvecChoix qac, int niveau) {
        questionCourante   = qac;
        modeReveal         = false;
        nbBonnesAttendue   = qac.getNbBonnesReponses();
        modeZeroReponse    = (nbBonnesAttendue == 0);
        selectedPositions.clear();
        aucuneSelectionnee = false;

        int index = qcmViewModel.getIndexCourant();
        int total = qcmViewModel.getTotal();
        binding.tvProgression.setText(getString(R.string.qcm_progression, index + 1, total));
        binding.pbProgression.setProgress((index * 100) / total);

        binding.tvEnonce.setText(qac.question.enonce);

        // ── Image + zoom ───────────────────────────────────────
        if (qac.hasImage()) {
            binding.flImageContainer.setVisibility(View.VISIBLE);
            File imageLocale = new File(
                    requireContext().getFilesDir(),
                    "images/questions/" + qac.question.imagePath);
            if (imageLocale.exists()) {
                Glide.with(this).load(imageLocale).centerCrop().into(binding.ivQuestionImage);
            } else {
                Glide.with(this)
                        .load(BASE_URL + qac.question.imagePath)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_close_clear_cancel)
                        .centerCrop()
                        .into(binding.ivQuestionImage);
            }
            // ✅ Clic sur l'image → zoom plein écran
            binding.ivQuestionImage.setOnClickListener(v ->
                    ouvrirZoomImage(qac.question.imagePath));
        } else {
            binding.flImageContainer.setVisibility(View.GONE);
            binding.ivQuestionImage.setOnClickListener(null);
        }

        adapter = new ChoixReponseAdapter(qac.choix);
        adapter.setListener((choix, position) -> toggleSelection(position));
        binding.rvChoix.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvChoix.setAdapter(adapter);

        aucuneBinding.getRoot().setVisibility(View.VISIBLE);
        aucuneBinding.getRoot().setAlpha(1f);
        aucuneBinding.getRoot().setEnabled(true);
        aucuneBinding.tvEtat.setVisibility(View.GONE);
        appliquerStyleAucune(ChoixReponseAdapter.Etat.NORMAL);

        binding.tvFeedback.setVisibility(View.GONE);
        binding.btnSuivant.setEnabled(false);
        binding.btnSuivant.setText(getString(R.string.qcm_suivant));

        if (niveau == 3) {
            binding.tvTimer.setVisibility(View.VISIBLE);
            demarrerTimer();
        } else {
            binding.tvTimer.setVisibility(View.GONE);
        }
    }

    // ──────────────────────────────────────────────────────────
    // Zoom plein écran de l'image
    // ──────────────────────────────────────────────────────────
    private void ouvrirZoomImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty() || !isAdded()) return;

        Dialog dialog = new Dialog(requireContext(),
                android.R.style.Theme_Black_NoTitleBar_Fullscreen);

        // Conteneur principal
        FrameLayout container = new FrameLayout(requireContext());
        container.setBackgroundColor(Color.parseColor("#0d0d1a"));

        // PhotoView — pinch-to-zoom + double-tap
        PhotoView photoView = new PhotoView(requireContext());
        FrameLayout.LayoutParams photoParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT);
        photoView.setLayoutParams(photoParams);

        File local = new File(requireContext().getFilesDir(),
                "images/questions/" + imagePath);
        if (local.exists()) {
            Glide.with(this).load(local).into(photoView);
        } else {
            Glide.with(this).load(BASE_URL + imagePath).into(photoView);
        }

        // Bouton fermer — coin supérieur droit
        ImageButton btnClose = new ImageButton(requireContext());
        btnClose.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
        btnClose.setColorFilter(Color.WHITE);
        btnClose.setBackgroundColor(Color.parseColor("#80000000"));
        FrameLayout.LayoutParams closeParams = new FrameLayout.LayoutParams(
                dpToPx(44), dpToPx(44));
        closeParams.gravity     = Gravity.TOP | Gravity.END;
        closeParams.topMargin   = dpToPx(16);
        closeParams.rightMargin = dpToPx(16);
        btnClose.setLayoutParams(closeParams);
        btnClose.setOnClickListener(v -> dialog.dismiss());

        // Indication bas d'écran
        TextView tvHint = new TextView(requireContext());
        tvHint.setText("Pincez pour zoomer  •  Double-tap pour agrandir");
        tvHint.setTextColor(Color.parseColor("#80FFFFFF"));
        tvHint.setTextSize(12f);
        tvHint.setGravity(Gravity.CENTER);
        tvHint.setPadding(0, 0, 0, dpToPx(20));
        FrameLayout.LayoutParams hintParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        hintParams.gravity = Gravity.BOTTOM;
        tvHint.setLayoutParams(hintParams);

        container.addView(photoView);
        container.addView(btnClose);
        container.addView(tvHint);

        dialog.setContentView(container);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
        }

        dialog.show();
    }

    // ──────────────────────────────────────────────────────────
    // Sélection toggle
    // ──────────────────────────────────────────────────────────
    private void toggleSelection(int position) {
        if (modeReveal) return;
        if (selectedPositions.contains(position)) {
            selectedPositions.remove(position);
            adapter.setEtat(position, ChoixReponseAdapter.Etat.NORMAL);
        } else {
            selectedPositions.add(position);
            adapter.setEtat(position, ChoixReponseAdapter.Etat.SELECTIONNE);
        }
        majBtnSuivant();
    }

    private void majBtnSuivant() {
        binding.btnSuivant.setEnabled(!selectedPositions.isEmpty() || aucuneSelectionnee);
    }

    // ──────────────────────────────────────────────────────────
    // Révélation
    // ──────────────────────────────────────────────────────────
    private void revelerReponses() {
        if (questionCourante == null) return;
        modeReveal = true;
        annulerTimer();
        adapter.setTousNonCliquables();
        aucuneBinding.getRoot().setEnabled(false);

        int bonnesSelectionnees    = 0;
        int mauvaisesSelectionnees = 0;
        int bonnesManquees         = 0;

        List<ChoixReponseEntity> choix = questionCourante.choix;

        if (modeZeroReponse) {
            for (int i = 0; i < choix.size(); i++) {
                if (selectedPositions.contains(i)) {
                    adapter.setEtat(i, ChoixReponseAdapter.Etat.MAUVAIS);
                    mauvaisesSelectionnees++;
                }
            }
            boolean correct = aucuneSelectionnee && mauvaisesSelectionnees == 0;
            appliquerStyleAucune(aucuneSelectionnee
                    ? ChoixReponseAdapter.Etat.CORRECT
                    : ChoixReponseAdapter.Etat.CORRECT_MANQUE);

            afficherFeedback(
                    correct ? getString(R.string.qcm_feedback_zero_correct)
                            : getString(R.string.qcm_feedback_zero_incorrect),
                    correct ? Color.parseColor("#2ECC9A")
                            : Color.parseColor("#E74C3C"));

            qcmViewModel.ajouterScoreDepuisBareme(
                    0, 0, mauvaisesSelectionnees, true, aucuneSelectionnee);

        } else {
            for (int i = 0; i < choix.size(); i++) {
                boolean estBonne  = choix.get(i).bonneReponse;
                boolean estSelect = selectedPositions.contains(i);

                if (estBonne && estSelect) {
                    adapter.setEtat(i, ChoixReponseAdapter.Etat.CORRECT);
                    bonnesSelectionnees++;
                } else if (estBonne) {
                    adapter.setEtat(i, ChoixReponseAdapter.Etat.CORRECT_MANQUE);
                    bonnesManquees++;
                } else if (estSelect) {
                    adapter.setEtat(i, ChoixReponseAdapter.Etat.MAUVAIS);
                    mauvaisesSelectionnees++;
                }
            }

            if (aucuneSelectionnee) {
                appliquerStyleAucune(ChoixReponseAdapter.Etat.MAUVAIS);
                mauvaisesSelectionnees++;
            } else {
                aucuneBinding.getRoot().setAlpha(0.3f);
            }

            String phrase;
            int    couleur;

            if (bonnesManquees == 0 && mauvaisesSelectionnees == 0) {
                phrase  = getString(R.string.qcm_feedback_toutes_trouvees);
                couleur = Color.parseColor("#2ECC9A");
            } else if (mauvaisesSelectionnees == 0) {
                phrase  = getString(R.string.qcm_feedback_partiel,
                        bonnesSelectionnees, nbBonnesAttendue);
                couleur = Color.parseColor("#F4A622");
            } else {
                phrase  = getString(R.string.qcm_feedback_avec_erreurs,
                        bonnesSelectionnees, nbBonnesAttendue, mauvaisesSelectionnees);
                couleur = Color.parseColor("#E74C3C");
            }
            afficherFeedback(phrase, couleur);

            qcmViewModel.ajouterScoreDepuisBareme(
                    nbBonnesAttendue, bonnesSelectionnees, mauvaisesSelectionnees,
                    false, false);
        }

        binding.btnSuivant.setEnabled(true);
        binding.btnSuivant.setText(getString(R.string.qcm_continuer));
    }

    // ──────────────────────────────────────────────────────────
    // Style "Aucune"
    // ──────────────────────────────────────────────────────────
    private void appliquerStyleAucune(ChoixReponseAdapter.Etat etat) {
        int    bgItem, bgLettre, txtLettre, borderColor;
        String symbole   = "";
        boolean showEtat = false;

        switch (etat) {
            case SELECTIONNE:
                bgItem      = Color.parseColor("#1a2a4a");
                bgLettre    = Color.parseColor("#3498DB");
                txtLettre   = Color.WHITE;
                borderColor = Color.parseColor("#3498DB");
                break;
            case CORRECT:
                bgItem      = Color.parseColor("#1a3a2a");
                bgLettre    = Color.parseColor("#2ECC9A");
                txtLettre   = Color.WHITE;
                borderColor = Color.parseColor("#2ECC9A");
                symbole     = "✓";
                showEtat    = true;
                break;
            case CORRECT_MANQUE:
                bgItem      = Color.parseColor("#3a2a10");
                bgLettre    = Color.parseColor("#E67E22");
                txtLettre   = Color.WHITE;
                borderColor = Color.parseColor("#E67E22");
                symbole     = "✓";
                showEtat    = true;
                break;
            case MAUVAIS:
                bgItem      = Color.parseColor("#3a1a1a");
                bgLettre    = Color.parseColor("#E74C3C");
                txtLettre   = Color.WHITE;
                borderColor = Color.parseColor("#E74C3C");
                symbole     = "✗";
                showEtat    = true;
                break;
            default:
                bgItem      = Color.parseColor("#1a1a2e");
                bgLettre    = Color.parseColor("#2a2a4a");
                txtLettre   = Color.parseColor("#F4A622");
                borderColor = Color.parseColor("#F4A622");
                break;
        }

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgItem);
        bg.setCornerRadius(28f);
        bg.setStroke(3, borderColor);
        aucuneBinding.getRoot().setBackground(bg);

        GradientDrawable cercle = new GradientDrawable();
        cercle.setShape(GradientDrawable.OVAL);
        cercle.setColor(bgLettre);
        aucuneBinding.tvLettre.setBackground(cercle);
        aucuneBinding.tvLettre.setTextColor(txtLettre);

        aucuneBinding.tvEtat.setVisibility(showEtat ? View.VISIBLE : View.GONE);
        aucuneBinding.tvEtat.setText(symbole);
        aucuneBinding.tvEtat.setTextColor(
                etat == ChoixReponseAdapter.Etat.MAUVAIS
                        ? Color.parseColor("#E74C3C")
                        : Color.parseColor("#2ECC9A"));
    }

    private void afficherFeedback(String texte, int couleur) {
        binding.tvFeedback.setVisibility(View.VISIBLE);
        binding.tvFeedback.setText(texte);
        binding.tvFeedback.setTextColor(couleur);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    // ──────────────────────────────────────────────────────────
    // Timer niveau 3
    // ──────────────────────────────────────────────────────────
    private void demarrerTimer() {
        annulerTimer();
        timer = new CountDownTimer(20_000, 1_000) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (binding == null) return;
                int s = (int) (millisUntilFinished / 1000);
                binding.tvTimer.setText(getString(R.string.qcm_timer, s));
                binding.tvTimer.setTextColor(s <= 5 ? Color.RED : Color.parseColor("#E74C3C"));
            }

            @Override
            public void onFinish() {
                if (binding == null || modeReveal) return;
                binding.tvTimer.setText(getString(R.string.qcm_timer, 0));
                if (!selectedPositions.isEmpty() || aucuneSelectionnee) {
                    revelerReponses();
                } else {
                    modeReveal = true;
                    adapter.setTousNonCliquables();
                    aucuneBinding.getRoot().setEnabled(false);
                    if (questionCourante != null) {
                        List<ChoixReponseEntity> choix = questionCourante.choix;
                        for (int i = 0; i < choix.size(); i++) {
                            if (choix.get(i).bonneReponse)
                                adapter.setEtat(i, ChoixReponseAdapter.Etat.CORRECT_MANQUE);
                        }
                    }
                    if (modeZeroReponse) {
                        appliquerStyleAucune(ChoixReponseAdapter.Etat.CORRECT_MANQUE);
                    } else {
                        aucuneBinding.getRoot().setAlpha(0.3f);
                    }
                    afficherFeedback(getString(R.string.qcm_feedback_incorrect),
                            Color.parseColor("#E74C3C"));
                    qcmViewModel.ajouterScoreDepuisBareme(
                            nbBonnesAttendue, 0, 0, modeZeroReponse, false);
                    binding.btnSuivant.setEnabled(true);
                    binding.btnSuivant.setText(getString(R.string.qcm_continuer));
                }
                binding.getRoot().postDelayed(() -> {
                    if (binding != null && !isDetached()) {
                        binding.tvFeedback.setVisibility(View.GONE);
                        qcmViewModel.suivant();
                    }
                }, 2000);
            }
        }.start();
    }

    private void annulerTimer() {
        if (timer != null) { timer.cancel(); timer = null; }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        annulerTimer();
        binding = null;
    }
}