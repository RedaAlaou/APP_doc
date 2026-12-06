package com.example.docmystere.ui.accueil;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.docmystere.databinding.FragmentAccueilBinding;
import com.example.docmystere.injection.ViewModelFactory;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.ui.configuration.ChoixBrancheFragment; // ← AJOUT
import com.example.docmystere.ui.configuration.ChoixModeFragment;
import com.example.docmystere.viewmodel.AccueilViewModel;

/**
 * Fragment d'accueil — écran principal de l'application.
 *
 * Affiche les boutons de choix du mode de jeu :
 *  - Mystère Diagnostique → ChoixModeFragment (sous-modes Mystère)
 *  - Diagnostic en solo   → à implémenter
 *  - Défi Tournant        → à implémenter
 *  - QCM                  → ChoixBrancheFragment (flow solo QCM)
 *
 * Le ViewModel est scopé à ce fragment uniquement.
 * La sync des données est déclenchée depuis AccueilViewModel au démarrage.
 */
public class AccueilFragment extends Fragment {

    // -------------------------------------------------------
    // Attributs
    // -------------------------------------------------------

    /** ViewBinding généré depuis fragment_accueil.xml */
    private FragmentAccueilBinding binding;

    /** ViewModel — gère la sync et le choix du mode */
    private AccueilViewModel viewModel;

    // -------------------------------------------------------
    // Cycle de vie
    // -------------------------------------------------------

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflation du layout via ViewBinding
        binding = FragmentAccueilBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialisation du ViewModel via la factory personnalisée
        ViewModelFactory factory = ViewModelFactory.getInstance(
                requireActivity().getApplication()
        );
        viewModel = new ViewModelProvider(this, factory).get(AccueilViewModel.class);

        // ---------------------------------------------------
        // Bouton Mystère Diagnostique
        // → Navigue vers ChoixModeFragment (choix entre ModeMystere
        //   et ModeMystereEtMauvaisDoc)
        // ---------------------------------------------------
        binding.btnModeMystere.setOnClickListener(v -> {
            ((MainActivity) requireActivity())
                    .replaceFragment(new ChoixModeFragment(), true);
        });

        // ---------------------------------------------------
        // Bouton Diagnostic en solo
        // → À implémenter
        // ---------------------------------------------------
        binding.btnModeSolo.setOnClickListener(v -> {
            // TODO : implémenter ModeDiagnosticSolo
        });

        // ---------------------------------------------------
        // Bouton Défi Tournant
        // → À implémenter
        // ---------------------------------------------------
        binding.btnModeDefi.setOnClickListener(v -> {
            // TODO : implémenter ModeDefiTournant
        });

        // ---------------------------------------------------
        // ✅ Bouton QCM — AJOUT
        // → Enregistre ModeQCM dans PartieEnCours puis navigue
        //   directement vers ChoixBrancheFragment (flow solo QCM :
        //   Branche → Spécialité → Niveau → Questions → Score)
        // ---------------------------------------------------
        binding.btnModeQcm.setOnClickListener(v -> {
            viewModel.choisirMode("ModeQCM");
            ((MainActivity) requireActivity())
                    .replaceFragment(new ChoixBrancheFragment(), true);
        });
    }

    // -------------------------------------------------------
    // Nettoyage
    // -------------------------------------------------------

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Éviter les fuites mémoire — binding libéré quand la vue est détruite
        binding = null;
    }
}