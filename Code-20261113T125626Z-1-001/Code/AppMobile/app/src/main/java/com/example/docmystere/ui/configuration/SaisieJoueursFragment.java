package com.example.docmystere.ui.configuration;

import android.app.Dialog;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.docmystere.R;
import com.docmystere.databinding.FragmentSaisieJoueursBinding;
import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.entity.AvatarEntity;
import com.example.docmystere.data.local.entity.CarteEntity;
import com.example.docmystere.injection.ViewModelFactory;
import com.example.docmystere.model.CartePathologie;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.ui.jeu.AttributionRoleFragment;
import com.example.docmystere.ui.jeu.ReglesJeuFragment;
import com.example.docmystere.viewmodel.AccueilViewModel;
import com.example.docmystere.viewmodel.SaisieJoueursViewModel;

import java.util.Collections;
import java.util.List;

/**
 * Fragment de saisie des joueurs.
 * Règles selon le mode choisi dans PartieEnCours :
 *   - ModeMystere             → min 3, max 12 joueurs
 *   - ModeMystereEtMauvaisDoc → min 4, max 12 joueurs
 * Clic long sur un joueur → dialog de suppression.
 * Carte médicale choisie aléatoirement après mélange.
 */
public class SaisieJoueursFragment extends Fragment {

    private static final String ARG_SPECIALITE_ID  = "specialiteId";
    private static final String ARG_SPECIALITE_NOM = "specialiteNom";

    // Règles par mode
    private static final int MAX_JOUEURS                 = 12;
    private static final int MIN_MYSTERE                 = 3;
    private static final int MIN_MYSTERE_MAUVAIS_DOCTEUR = 4;

    private FragmentSaisieJoueursBinding binding;
    private SaisieJoueursViewModel       viewModel;
    private AvatarEntity                 avatarSelectionne;
    private int                          specialiteId;

    // Règles dynamiques selon le mode
    private int    minJoueurs;
    private String modeChoisi;

    public static SaisieJoueursFragment newInstance(int specialiteId, String specialiteNom) {
        SaisieJoueursFragment f = new SaisieJoueursFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SPECIALITE_ID, specialiteId);
        args.putString(ARG_SPECIALITE_NOM, specialiteNom);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSaisieJoueursBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        specialiteId = getArguments() != null
                ? getArguments().getInt(ARG_SPECIALITE_ID) : 0;

        ViewModelFactory factory = ViewModelFactory.getInstance(
                requireActivity().getApplication()
        );

        // Récupérer le mode choisi depuis AccueilViewModel
        AccueilViewModel accueilViewModel = new androidx.lifecycle.ViewModelProvider(
                requireActivity(), factory).get(AccueilViewModel.class);
        modeChoisi = accueilViewModel.getModeChoisi();

        // Définir le minimum selon le mode
        if ("ModeMystereEtMauvaisDoc".equals(modeChoisi)) {
            minJoueurs = MIN_MYSTERE_MAUVAIS_DOCTEUR;
            binding.tvMode.setText("Mode : Mystère & Mauvais Docteur");
            binding.tvRegleJoueurs.setText("Entre " + minJoueurs + " et " + MAX_JOUEURS + " joueurs");
        } else {
            minJoueurs = MIN_MYSTERE;
            binding.tvMode.setText("Mode : Mystère");
            binding.tvRegleJoueurs.setText("Entre " + minJoueurs + " et " + MAX_JOUEURS + " joueurs");
        }

        viewModel = new androidx.lifecycle.ViewModelProvider(this, factory)
                .get(SaisieJoueursViewModel.class);

        // RecyclerView grille 2 colonnes
        binding.rvJoueurs.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        // Espacement uniforme entre les cards
        binding.rvJoueurs.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                       @NonNull RecyclerView parent,
                                       @NonNull RecyclerView.State state) {
                outRect.left   = 8;
                outRect.right  = 8;
                outRect.top    = 8;
                outRect.bottom = 8;
            }
        });

        // Observer les joueurs
        viewModel.joueurs.observe(getViewLifecycleOwner(), joueurs -> {

            // Adapter avec clic long → suppression
            JoueurAdapter adapter = new JoueurAdapter(joueurs, position ->
                    viewModel.supprimerJoueur(position)
            );
            binding.rvJoueurs.setAdapter(adapter);

            int nb = joueurs.size();

            // Bouton commencer actif seulement si min atteint et max non dépassé
            boolean peutCommencer = nb >= minJoueurs && nb <= MAX_JOUEURS;
            binding.btnCommencer.setEnabled(peutCommencer);
            binding.btnCommencer.setText("Voir les règles (" + nb + "/" + MAX_JOUEURS + ")");

            // Masquer le bouton ajouter si max atteint
            binding.btnAjouter.setVisibility(nb >= MAX_JOUEURS ? View.GONE : View.VISIBLE);

            // Afficher un message si minimum pas encore atteint
            int manquants = minJoueurs - nb;
            if (manquants > 0) {
                binding.tvMinInfo.setVisibility(View.VISIBLE);
                binding.tvMinInfo.setText("Encore " + manquants + " joueur(s) requis");
            } else {
                binding.tvMinInfo.setVisibility(View.GONE);
            }
        });

        // Observer les erreurs
        viewModel.erreur.observe(getViewLifecycleOwner(), erreur -> {
            if (erreur != null)
                Toast.makeText(requireContext(), erreur, Toast.LENGTH_SHORT).show();
        });

        // Bouton ajouter un participant → dialog
        binding.btnAjouter.setOnClickListener(v -> ouvrirDialogAjout());

        // Bouton commencer → charger carte et démarrer
        binding.btnCommencer.setOnClickListener(v -> chargerCarteEtDemarrer());

        //binding.btnRetour.setOnClickListener(v -> requireActivity().onBackPressed());
    }

    /**
     * Ouvre le dialog d'ajout de joueur.
     * Grille d'avatars + champ nom + bouton confirmer.
     */
    private void ouvrirDialogAjout() {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_ajout_joueur);
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );

        androidx.recyclerview.widget.RecyclerView rvAvatars =
                dialog.findViewById(R.id.rv_avatars);
        rvAvatars.setLayoutManager(new GridLayoutManager(requireContext(), 3));

        viewModel.avatars.observe(getViewLifecycleOwner(), avatars -> {
            if (avatars == null) return;
            AvatarAdapter adapter = new AvatarAdapter(avatars, avatar ->
                    avatarSelectionne = avatar
            );
            rvAvatars.setAdapter(adapter);
        });

        android.widget.EditText etNom = dialog.findViewById(R.id.et_nom_joueur);

        dialog.findViewById(R.id.btn_annuler).setOnClickListener(v -> dialog.dismiss());

        dialog.findViewById(R.id.btn_ajouter_confirm).setOnClickListener(v -> {
            String nom = etNom.getText().toString().trim();
            if (nom.isEmpty()) {
                Toast.makeText(requireContext(), "Entrez un nom", Toast.LENGTH_SHORT).show();
                return;
            }
            if (avatarSelectionne == null) {
                Toast.makeText(requireContext(), "Choisissez un avatar", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.ajouterJoueur(nom, avatarSelectionne);
            avatarSelectionne = null;
            dialog.dismiss();
        });

        dialog.show();
    }

    /**
     * Mélange les cartes de la spécialité puis choisit la première
     * après mélange — évite de toujours tomber sur la même carte.
     */
    private void chargerCarteEtDemarrer() {
        AppDatabase.dbExecutor.execute(() -> {
            // Utiliser la méthode synchrone au lieu de LiveData.getValue()
            List<CarteEntity> cartes = AppDatabase
                    .getInstance(requireContext())
                    .carteDao()
                    .getBySpecialiteSync(specialiteId);

            if (cartes != null && !cartes.isEmpty()) {
                // Mélanger les cartes pour éviter toujours la même
                Collections.shuffle(cartes);
                CartePathologie carte = CartePathologie.fromEntity(cartes.get(0));
                PartieEnCours.getInstance().setCarte(carte);
            }

            requireActivity().runOnUiThread(() -> viewModel.validerEtLancer());
        });
    }
    @Override
    public void onStart() {
        super.onStart();
        viewModel.partiePrete.observe(getViewLifecycleOwner(), prete -> {
            if (Boolean.TRUE.equals(prete)) {
                PartieEnCours.getInstance().demarrer();
                // ✅ Règles du jeu avant de lancer la partie
                ((MainActivity) requireActivity())
                        .replaceFragment(new ReglesJeuFragment(), false);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}