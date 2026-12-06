package com.example.docmystere.ui.jeu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.docmystere.databinding.FragmentPhaseQuestionsBinding;
import com.example.docmystere.injection.ViewModelFactory;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.PhaseQuestion;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.viewmodel.JeuViewModel;


/**
 * Fragment Phase de Questions (normale et bonus).
 * Fond sombre + titre orange + carte poseur/cible + bouton Suivant.
 */
public class PhaseQuestionsFragment extends Fragment {

    private static final String ARG_EST_BONUS = "estBonus";

    private FragmentPhaseQuestionsBinding binding;
    private JeuViewModel viewModel;
    private boolean estBonus;

    public static PhaseQuestionsFragment newInstance(boolean estBonus) {
        PhaseQuestionsFragment f = new PhaseQuestionsFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_EST_BONUS, estBonus);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPhaseQuestionsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        estBonus = getArguments() != null
                && getArguments().getBoolean(ARG_EST_BONUS, false);

        ViewModelFactory factory = ViewModelFactory.getInstance(
                requireActivity().getApplication()
        );
        viewModel = new ViewModelProvider(requireActivity(), factory)
                .get(JeuViewModel.class);

        // Titre selon le type de phase
        binding.tvTitre.setText(estBonus ? "Questions bonus" : "Phase de questions");
        com.example.docmystere.ui.common.Anim.demarrerAvd(binding.ivEcg);
        com.example.docmystere.ui.common.Anim.effetAppui(binding.btnSuivant);

        // Afficher la phase courante
        afficherPhaseCourante();

        // Bouton Suivant
        binding.btnSuivant.setOnClickListener(v -> {
            PartieEnCours partie = PartieEnCours.getInstance();
            if (partie.hasNextPhase()) {
                partie.passerTourSuivant();
                afficherPhaseCourante();
            } else {
                // Phase terminée → Vote
                ((MainActivity) requireActivity())
                        .replaceFragment(new VoteFragment(), false);
            }
        });
    }

    private void afficherPhaseCourante() {
        PartieEnCours partie = PartieEnCours.getInstance();
        PhaseQuestion phase  = partie.getPhaseCourante();
        if (phase == null) return;

        binding.tvPoseur.setText(phase.getPoseur().getNom());
        binding.tvCible.setText(phase.getCible().getNom());
        binding.tvProgression.setText(
                "Question " + phase.getNumeroQuestion() + " / " + phase.getTotalQuestions()
        );

        // Avatars sur pastille pastel
        com.example.docmystere.ui.common.Avatars.afficher(binding.ivAvatarPoseur, phase.getPoseur());
        com.example.docmystere.ui.common.Avatars.afficher(binding.ivAvatarCible, phase.getCible());
        binding.ivAvatarPoseur.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                com.example.docmystere.ui.common.Avatars.couleur(phase.getPoseur().getNom())));
        binding.ivAvatarCible.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                com.example.docmystere.ui.common.Avatars.couleur(phase.getCible().getNom())));

        binding.btnSuivant.setText(partie.hasNextPhase() ? "Question suivante" : "Passer au vote");

        // Animation : la carte du duel « pop », la flèche glisse
        com.example.docmystere.ui.common.Anim.popIn(binding.ivAvatarPoseur, 0);
        com.example.docmystere.ui.common.Anim.slideUp(binding.tvPoseur, 60);
        com.example.docmystere.ui.common.Anim.popIn(binding.layoutFleche, 160);
        com.example.docmystere.ui.common.Anim.popIn(binding.ivAvatarCible, 240);
        com.example.docmystere.ui.common.Anim.slideUp(binding.tvCible, 300);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
