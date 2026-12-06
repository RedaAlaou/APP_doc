package com.example.docmystere.ui.accueil;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.docmystere.databinding.FragmentAccueilBinding;
import com.example.docmystere.injection.ViewModelFactory;
import com.example.docmystere.model.Session;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.ui.common.Anim;
import com.example.docmystere.ui.common.Dialogues;
import com.example.docmystere.ui.configuration.ChoixBrancheFragment;
import com.example.docmystere.ui.configuration.ChoixModeFragment;
import com.example.docmystere.ui.historique.HistoriqueFragment;
import com.example.docmystere.viewmodel.AccueilViewModel;

/**
 * Accueil — choix du mode de jeu.
 *  - Mystère Diagnostic → ChoixModeFragment
 *  - QCM                → ChoixBrancheFragment (flow solo QCM)
 *  - Solo / Défi        → bientôt
 * En haut à droite : historique des parties et export pour la thèse.
 * Si une session est en cours (joueurs gardés), un bandeau la rappelle.
 */
public class AccueilFragment extends Fragment {

    private FragmentAccueilBinding binding;
    private AccueilViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAccueilBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = ViewModelFactory.getInstance(requireActivity().getApplication());
        viewModel = new ViewModelProvider(this, factory).get(AccueilViewModel.class);

        // Vie : décor flottant, mascotte, trophée, apparition en cascade
        Anim.demarrerAvd(binding.ivDeco);
        Anim.demarrerAvd(binding.ivMascotte);
        Anim.demarrerAvd(binding.ivModeDefi);
        Anim.flotter(binding.ivMascotte, 4, 1700);
        Anim.cascade(binding.llContenu, 0, 70);
        Anim.effetAppui(binding.btnModeMystere, binding.btnModeQcm,
                binding.btnModeSolo, binding.btnModeDefi, binding.ivHistorique);

        afficherSession();

        binding.btnModeMystere.setOnClickListener(v ->
                ((MainActivity) requireActivity()).replaceFragment(new ChoixModeFragment(), true));

        binding.btnModeQcm.setOnClickListener(v -> {
            viewModel.choisirMode("ModeQCM");
            ((MainActivity) requireActivity()).replaceFragment(new ChoixBrancheFragment(), true);
        });

        View.OnClickListener bientot = v -> {
            Anim.secouer(v);
            Toast.makeText(requireContext(), "Ce mode arrive bientôt !", Toast.LENGTH_SHORT).show();
        };
        binding.btnModeSolo.setOnClickListener(bientot);
        binding.btnModeDefi.setOnClickListener(bientot);

        binding.ivHistorique.setOnClickListener(v ->
                ((MainActivity) requireActivity()).replaceFragment(new HistoriqueFragment(), true));

        binding.btnNouvelleSession.setOnClickListener(v ->
                Dialogues.confirmer(requireContext(),
                        "Nouvelle session ?",
                        "Les joueurs et les scores cumulés seront oubliés. "
                                + "Les parties déjà enregistrées pour la thèse sont conservées.",
                        "Réinitialiser",
                        () -> {
                            Session.get(requireContext()).nouvelleSession();
                            afficherSession();
                        }));
    }

    private void afficherSession() {
        Session s = Session.get(requireContext());
        if (!s.estActive()) {
            binding.layoutSession.setVisibility(View.GONE);
            return;
        }
        binding.layoutSession.setVisibility(View.VISIBLE);
        int n = s.getJoueurs().size();
        int m = s.getManchesJouees();
        binding.tvSession.setText("Session en cours · " + n + " joueurs · "
                + m + (m > 1 ? " manches jouées" : " manche jouée"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
