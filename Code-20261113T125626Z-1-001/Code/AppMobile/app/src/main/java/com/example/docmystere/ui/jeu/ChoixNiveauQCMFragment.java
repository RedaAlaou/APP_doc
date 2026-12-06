package com.example.docmystere.ui.jeu;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.docmystere.R;
import com.docmystere.databinding.FragmentChoixNiveauQcmBinding;
import com.example.docmystere.data.local.entity.AvatarEntity;
import com.example.docmystere.data.repository.AvatarRepository;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.ui.configuration.AvatarAdapter;

/**
 * Fragment de configuration avant le QCM.
 *
 * Flux :
 *  1. Cliquer "Choisir mon avatar" → dialog (avatar + nom saisis dans le dialog)
 *  2. Confirmer → avatar et nom s'affichent en lecture seule dans le profil
 *  3. Cocher un niveau via RadioButton
 *  4. Cliquer "Suivant" → PretQCMFragment → QuestionQCMFragment
 *
 * Le nom est saisi UNIQUEMENT dans le dialog, jamais directement sur le fragment.
 */
public class ChoixNiveauQCMFragment extends Fragment {

    private static final String ARG_SPECIALITE_ID  = "specialiteId";
    private static final String ARG_SPECIALITE_NOM = "specialiteNom";

    private FragmentChoixNiveauQcmBinding binding;

    /** Avatar sélectionné et confirmé via le dialog */
    private AvatarEntity avatarSelectionne = null;

    /** Nom saisi dans le dialog et confirmé */
    private String nomJoueurConfirme = "";

    /** Niveau sélectionné via les RadioButtons (0 si aucun) */
    private int niveauSelectionne = 0;

    /** Repository des avatars */
    private AvatarRepository avatarRepository;

    public static ChoixNiveauQCMFragment newInstance(int specialiteId, String specialiteNom) {
        ChoixNiveauQCMFragment f = new ChoixNiveauQCMFragment();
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
        binding = FragmentChoixNiveauQcmBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Récupération des arguments
        int specialiteId = getArguments() != null
                ? getArguments().getInt(ARG_SPECIALITE_ID) : 0;
        String specialiteNom = getArguments() != null
                ? getArguments().getString(ARG_SPECIALITE_NOM, "") : "";

        // Affichage du nom de la spécialité
        binding.tvSpecialiteNom.setText(specialiteNom);

        // Initialisation du repository avatars
        avatarRepository = new AvatarRepository(requireContext());

        // Bouton "Suivant" désactivé par défaut
        binding.btnSuivant.setEnabled(false);

        // Bouton "Choisir mon avatar" → ouvre le dialog
        binding.btnChoisirAvatar.setOnClickListener(v -> ouvrirDialogAvatar());

        // RadioButtons — exclusion manuelle
        binding.rbNiveau1.setOnCheckedChangeListener((btn, checked) -> {
            if (checked) {
                binding.rbNiveau2.setChecked(false);
                binding.rbNiveau3.setChecked(false);
                niveauSelectionne = 1;
                mettreAJourBtnSuivant();
            }
        });

        binding.rbNiveau2.setOnCheckedChangeListener((btn, checked) -> {
            if (checked) {
                binding.rbNiveau1.setChecked(false);
                binding.rbNiveau3.setChecked(false);
                niveauSelectionne = 2;
                mettreAJourBtnSuivant();
            }
        });

        binding.rbNiveau3.setOnCheckedChangeListener((btn, checked) -> {
            if (checked) {
                binding.rbNiveau1.setChecked(false);
                binding.rbNiveau2.setChecked(false);
                niveauSelectionne = 3;
                mettreAJourBtnSuivant();
            }
        });

        // Bouton Suivant → PretQCMFragment (nouvelle interface intermédiaire)
        binding.btnSuivant.setOnClickListener(v -> {
            PretQCMFragment fragment = PretQCMFragment.newInstance(
                    specialiteId,
                    specialiteNom,
                    niveauSelectionne,
                    avatarSelectionne.imageRes,
                    nomJoueurConfirme
            );
            ((MainActivity) requireActivity()).replaceFragment(fragment, true);
        });
    }

    /**
     * Ouvre le dialog de sélection d'avatar et de saisie du nom.
     * Réutilise dialog_ajout_joueur.xml du Mode Mystère.
     */
    private void ouvrirDialogAvatar() {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_ajout_joueur);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );

        // RecyclerView grille d'avatars (3 colonnes)
        RecyclerView rvAvatars = dialog.findViewById(R.id.rv_avatars);
        rvAvatars.setLayoutManager(new GridLayoutManager(requireContext(), 3));

        // Avatar temporairement sélectionné dans le dialog
        final AvatarEntity[] avatarTemp = {null};

        // Charger les avatars depuis Room
        avatarRepository.getAll().observe(getViewLifecycleOwner(), avatars -> {
            if (avatars == null) return;
            AvatarAdapter adapter = new AvatarAdapter(avatars, avatar -> {
                avatarTemp[0] = avatar;
                EditText etNom = dialog.findViewById(R.id.et_nom_joueur);
                if (etNom.getText().toString().trim().isEmpty()) {
                    etNom.setText(avatar.nom);
                }
            });
            rvAvatars.setAdapter(adapter);
        });

        EditText etNomDialog = dialog.findViewById(R.id.et_nom_joueur);

        // Bouton annuler
        dialog.findViewById(R.id.btn_annuler).setOnClickListener(v -> dialog.dismiss());

        // Bouton confirmer
        dialog.findViewById(R.id.btn_ajouter_confirm).setOnClickListener(v -> {
            if (avatarTemp[0] == null) {
                Toast.makeText(requireContext(),
                        "Veuillez choisir un avatar.", Toast.LENGTH_SHORT).show();
                return;
            }

            String nomSaisi = etNomDialog.getText().toString().trim();
            if (nomSaisi.isEmpty()) {
                nomSaisi = avatarTemp[0].nom;
            }

            // Confirmer avatar et nom
            avatarSelectionne  = avatarTemp[0];
            nomJoueurConfirme  = nomSaisi;

            // Afficher l'avatar dans le profil
            int resId = requireContext().getResources().getIdentifier(
                    avatarSelectionne.imageRes, "drawable",
                    requireContext().getPackageName()
            );
            if (resId != 0) {
                binding.ivAvatarSelectionne.setImageResource(resId);
            }

            // Afficher le nom confirmé
            binding.tvNomJoueur.setText(nomJoueurConfirme);

            mettreAJourBtnSuivant();
            dialog.dismiss();
        });

        dialog.show();
    }

    /**
     * Active le bouton "Suivant" seulement si avatar confirmé + niveau coché.
     */
    private void mettreAJourBtnSuivant() {
        boolean pret = avatarSelectionne != null && niveauSelectionne > 0;
        binding.btnSuivant.setEnabled(pret);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}