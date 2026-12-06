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
        binding.tvTitre.setText(estBonus ? "Questions Bonus" : "Phase de Questions");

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

        // Afficher les avatars
        if (phase.getPoseur().getAvatar() != null) {
            int resId = requireContext().getResources().getIdentifier(
                    phase.getPoseur().getAvatar().getImageRes(),
                    "drawable", requireContext().getPackageName()
            );
            if (resId != 0) binding.ivAvatarPoseur.setImageResource(resId);
        }
        if (phase.getCible().getAvatar() != null) {
            int resId = requireContext().getResources().getIdentifier(
                    phase.getCible().getAvatar().getImageRes(),
                    "drawable", requireContext().getPackageName()
            );
            if (resId != 0) binding.ivAvatarCible.setImageResource(resId);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
