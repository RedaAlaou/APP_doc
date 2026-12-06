package com.example.docmystere.ui.configuration;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.docmystere.databinding.FragmentChoixSpecialiteBinding;
import com.example.docmystere.data.repository.QuestionRepository; // ← AJOUT
import com.example.docmystere.injection.ViewModelFactory;
import com.example.docmystere.model.PartieEnCours;               // ← AJOUT
import com.example.docmystere.model.modes.ModeQCM;               // ← AJOUT
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.ui.jeu.ChoixNiveauQCMFragment;     // ← AJOUT
import com.example.docmystere.viewmodel.ConfigurationViewModel;

/**
 * Fragment de choix de spécialité.
 *
 * Vérifie qu'une spécialité est opérationnelle avant de naviguer.
 *
 * Mode normal (Mystère / Solo / Défi) :
 *   → Opérationnelle si elle a au moins une carte ET un différentiel
 *   → Navigation vers SaisieJoueursFragment
 *
 * Mode QCM :
 *   → Opérationnelle si elle a au moins 10 questions
 *   → Navigation vers ChoixNiveauQCMFragment
 *   → Sync des questions déclenchée en arrière-plan au clic
 */
public class ChoixSpecialiteFragment extends Fragment {

    // -------------------------------------------------------
    // Constantes — clés des arguments du fragment
    // -------------------------------------------------------

    private static final String ARG_BRANCHE_ID  = "brancheId";
    private static final String ARG_BRANCHE_NOM = "brancheNom";

    // -------------------------------------------------------
    // Attributs
    // -------------------------------------------------------

    /** ViewBinding généré depuis fragment_choix_specialite.xml */
    private FragmentChoixSpecialiteBinding binding;

    /** ViewModel partagé avec ChoixBrancheFragment (scopé à l'Activity) */
    private ConfigurationViewModel configViewModel;

    /** ID de la spécialité en cours de vérification (-1 si aucune) */
    private int    specialiteIdEnAttente  = -1;

    /** Nom de la spécialité en cours de vérification */
    private String specialiteNomEnAttente = "";

    /**
     * Indique si la vérification en cours est pour le mode QCM.
     * Permet à l'observer de naviguer vers le bon fragment.
     */
    private boolean modeQCMEnAttente = false; // ← AJOUT

    // -------------------------------------------------------
    // Factory
    // -------------------------------------------------------

    /**
     * Crée une instance du fragment avec les arguments de la branche sélectionnée.
     *
     * @param brancheId  ID de la branche
     * @param brancheNom Nom affiché en sous-titre
     */
    public static ChoixSpecialiteFragment newInstance(int brancheId, String brancheNom) {
        ChoixSpecialiteFragment fragment = new ChoixSpecialiteFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_BRANCHE_ID, brancheId);
        args.putString(ARG_BRANCHE_NOM, brancheNom);
        fragment.setArguments(args);
        return fragment;
    }

    // -------------------------------------------------------
    // Cycle de vie
    // -------------------------------------------------------

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentChoixSpecialiteBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Récupération des arguments transmis par ChoixBrancheFragment
        int brancheId = getArguments() != null
                ? getArguments().getInt(ARG_BRANCHE_ID) : 0;
        String brancheNom = getArguments() != null
                ? getArguments().getString(ARG_BRANCHE_NOM, "") : "";

        // Titres de l'écran
        binding.tvTitre.setText("Choisissez une spécialité");
        binding.tvSousTitre.setText(brancheNom);

        // ViewModel scopé à l'Activity (partagé entre les fragments de configuration)
        ViewModelFactory factory = ViewModelFactory.getInstance(
                requireActivity().getApplication()
        );
        configViewModel = new ViewModelProvider(requireActivity(), factory)
                .get(ConfigurationViewModel.class);

        // RecyclerView en grille 2 colonnes
        binding.rvSpecialites.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        // Espacement uniforme entre les cards de spécialité
        binding.rvSpecialites.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                       @NonNull RecyclerView parent,
                                       @NonNull RecyclerView.State state) {
                outRect.left   = 12;
                outRect.right  = 12;
                outRect.top    = 12;
                outRect.bottom = 12;
            }
        });

        // Charger les spécialités de la branche sélectionnée
        configViewModel.chargerSpecialites(brancheId);

        // ---------------------------------------------------
        // Observer la liste des spécialités (Room LiveData)
        // Mise à jour automatique après sync réseau
        // ---------------------------------------------------
        configViewModel.specialites.observe(getViewLifecycleOwner(), specialites -> {
            if (specialites == null || specialites.isEmpty()) return;

            SpecialiteAdapter adapter = new SpecialiteAdapter(specialites, specialite -> {

                // Mémoriser la spécialité cliquée pour l'utiliser dans l'observer
                specialiteIdEnAttente  = specialite.id;
                specialiteNomEnAttente = specialite.nom;

                // ✅ Détecter si on est en mode QCM
                modeQCMEnAttente = PartieEnCours.getInstance().getModeJeu() instanceof ModeQCM;

                if (modeQCMEnAttente) {
                    // Mode QCM — sync des questions en arrière-plan (offline-first)
                    // Vérification (≥ 10 questions) lancée APRÈS la sync (succès ou échec),
                    // sinon Room peut encore être vide au moment du comptage
                    final int idSpecialite = specialite.id;
                    new QuestionRepository(requireContext())
                            .syncBySpecialite(idSpecialite, () ->
                                    configViewModel.verifierSpecialiteOperationnelleQCM(idSpecialite));

                } else {
                    // Mode normal — vérification cartes + différentiels
                    configViewModel.verifierSpecialiteOperationnelle(specialite.id);
                }
            });
            binding.rvSpecialites.setAdapter(adapter);
        });

        // ---------------------------------------------------
        // Observer le résultat de la vérification opérationnelle
        // Partagé entre mode normal et mode QCM via le même LiveData
        // ---------------------------------------------------
        configViewModel.getSpecialiteOperationnelle().observe(getViewLifecycleOwner(), operationnelle -> {

            // Ignorer les émissions parasites (LiveData sticky)
            if (specialiteIdEnAttente == -1) return;

            if (Boolean.TRUE.equals(operationnelle)) {

                if (modeQCMEnAttente) {
                    // ✅ Mode QCM opérationnel → choix du niveau (1, 2 ou 3)
                    ChoixNiveauQCMFragment fragment = ChoixNiveauQCMFragment.newInstance(
                            specialiteIdEnAttente, specialiteNomEnAttente
                    );
                    ((MainActivity) requireActivity()).replaceFragment(fragment, true);

                } else {
                    // ✅ Mode normal opérationnel → saisie des joueurs
                    SaisieJoueursFragment fragment = SaisieJoueursFragment.newInstance(
                            specialiteIdEnAttente, specialiteNomEnAttente
                    );
                    ((MainActivity) requireActivity()).replaceFragment(fragment, true);
                }

            } else {
                // ❌ Spécialité non opérationnelle → message Toast
                Toast.makeText(
                        requireContext(),
                        "La spécialité \"" + specialiteNomEnAttente +
                                "\" n'est pas encore totalement opérationnelle.",
                        Toast.LENGTH_LONG
                ).show();
            }

            // Réinitialiser l'état d'attente après traitement
            specialiteIdEnAttente  = -1;
            specialiteNomEnAttente = "";
            modeQCMEnAttente       = false; // ← AJOUT
        });

        // binding.btnRetour.setOnClickListener(v -> requireActivity().onBackPressed());
    }

    // -------------------------------------------------------
    // Nettoyage
    // -------------------------------------------------------

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Libérer le binding pour éviter les fuites mémoire
        binding = null;
    }
}