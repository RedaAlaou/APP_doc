package com.example.docmystere.ui.jeu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.docmystere.databinding.FragmentActionSpecialeBinding;
import com.example.docmystere.model.CartePathologie;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.ui.MainActivity;

/**
 * Fragment action spéciale — Dernière chance du Doc Mystère.
 *
 * Flux :
 *   1. Joueur tape son diagnostic
 *   2. Résultat affiché (trouvé / pas trouvé) + gagnants si fin de partie
 *   3. Bouton continuer → suite du jeu ou classement
 */
public class ActionSpecialeFragment extends Fragment {

    private static final String ARG_NOM = "nom";

    private FragmentActionSpecialeBinding binding;

    public static ActionSpecialeFragment newInstance(String nom) {
        ActionSpecialeFragment f = new ActionSpecialeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_NOM, nom);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentActionSpecialeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String nom = getArguments() != null
                ? getArguments().getString(ARG_NOM, "") : "";

        // Titre avec le nom du joueur
        binding.tvTitreDevinette.setText(
                "Dernière chance " + nom + " !\nDevinez le diagnostic..."
        );

        binding.btnAller.setOnClickListener(v -> validerReponse());

        // Valider via le clavier
        binding.etReponse.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                validerReponse();
                return true;
            }
            return false;
        });
    }

    /**
     * Valide la réponse et affiche le résultat dans le même écran.
     */
    private void validerReponse() {
        String reponse = binding.etReponse.getText().toString().trim();
        if (reponse.isEmpty()) return;

        // Cacher le clavier
        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(
                binding.etReponse.getWindowToken(), 0
        );

        CartePathologie carte = PartieEnCours.getInstance().getCarte();
        boolean correct = carte != null && carte.getNom() != null &&
                normaliser(carte.getNom()).equals(normaliser(reponse));

        String modeNom = PartieEnCours.getInstance().getModeJeu() != null
                ? PartieEnCours.getInstance().getModeJeu().getClass().getSimpleName()
                : "ModeMystere";

        // Cacher la zone saisie et le titre — afficher la zone résultat
        binding.layoutSaisie.setVisibility(View.GONE);
        binding.tvTitreDevinette.setVisibility(View.GONE);
        binding.layoutResultat.setVisibility(View.VISIBLE);

        if (correct) {
            // ✅ Bonne réponse — Doc Mystère a deviné
            afficherResultat(true, carte.getNom());
            PartieEnCours.getInstance().setResultatVictoire("doc_mystere");

            // Gagnants : Doc Mystère + Mauvais Doc si actif
            StringBuilder gagnants = new StringBuilder("🏆 Gagnants :\n");
            gagnants.append("• Doc Mystère");
            if ("ModeMystereEtMauvaisDoc".equals(modeNom)) {
                for (Joueur j : PartieEnCours.getInstance().getJoueursActifs()) {
                    if (j.isMauvaisDoc()) {
                        gagnants.append("\n• ").append(j.getNom())
                                .append(" (Mauvais Docteur)");
                    }
                }
            }
            afficherGagnants(gagnants.toString());
            binding.btnContinuerResultat.setText("Voir le classement");
            binding.btnContinuerResultat.setOnClickListener(v ->
                    naviguerFinPartie(true, carte.getNom())
            );

        } else {
            // ❌ Mauvaise réponse — Doc Mystère n'a pas deviné
            afficherResultat(false, carte != null ? carte.getNom() : "");

            if ("ModeMystereEtMauvaisDoc".equals(modeNom)) {
                boolean mauvaisDocActif = false;
                for (Joueur j : PartieEnCours.getInstance().getJoueursActifs()) {
                    if (j.isMauvaisDoc()) { mauvaisDocActif = true; break; }
                }

                if (mauvaisDocActif) {
                    PartieEnCours partie = PartieEnCours.getInstance();

                    if (partie.verifierVictoire()) {
                        // Fin de partie — afficher gagnants
                        afficherGagnantsDepuisActifs();
                        binding.btnContinuerResultat.setText("Voir le classement");
                        binding.btnContinuerResultat.setOnClickListener(v ->
                                naviguerFinPartie(false, carte != null ? carte.getNom() : "")
                        );
                    } else {
                        // Jeu continue
                        binding.tvGagnants.setVisibility(View.GONE);
                        binding.btnContinuerResultat.setText("La partie continue !");
                        binding.btnContinuerResultat.setOnClickListener(v -> {
                            partie.getModeJeu().regenererPhases(partie);
                            ((MainActivity) requireActivity())
                                    .replaceFragment(
                                            PhaseQuestionsFragment.newInstance(true), false
                                    );
                        });
                    }
                } else {
                    // Mauvais Doc déjà éliminé → Bons Docteurs gagnent
                    PartieEnCours.getInstance().setResultatVictoire("medecins");
                    afficherGagnantsBosMedecins();
                    binding.btnContinuerResultat.setText("Voir le classement");
                    binding.btnContinuerResultat.setOnClickListener(v ->
                            naviguerFinPartie(false, carte != null ? carte.getNom() : "")
                    );
                }

            } else {
                // Mode Mystère simple → Médecins gagnent
                PartieEnCours.getInstance().setResultatVictoire("medecins");
                afficherGagnantsBosMedecins();
                binding.btnContinuerResultat.setText("Voir le classement");
                binding.btnContinuerResultat.setOnClickListener(v ->
                        naviguerFinPartie(false, carte != null ? carte.getNom() : "")
                );
            }
        }
    }

    /**
     * Normalise un diagnostic pour la comparaison :
     * minuscules, sans accents, sans ponctuation, espaces simplifiés.
     * Ex : "Pneumonie  aiguë !" et "pneumonie aigue" → "pneumonie aigue"
     */
    static String normaliser(String texte) {
        if (texte == null) return "";
        String sansAccents = java.text.Normalizer
                .normalize(texte, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase(java.util.Locale.ROOT)
                .replace("œ", "oe").replace("æ", "ae")
                .replaceAll("[^a-z0-9]+", " ")
                .trim();
    }

    /**
     * Affiche l'icône et le message de résultat.
     */
    private void afficherResultat(boolean correct, String bonneReponse) {
        if (correct) {
            // Bonne réponse — icône verte
            binding.tvIconeResultat.setText("✓");
            binding.tvIconeResultat.setTextColor(
                    android.graphics.Color.parseColor("#2ECC71")
            );
            binding.tvResultatTitre.setText("Bravo ! Vous avez trouvé !");
            binding.tvBonneReponse.setText("Le diagnostic était : " + bonneReponse);
        } else {
            // Mauvaise réponse — icône rouge
            binding.tvIconeResultat.setText("✗");
            binding.tvIconeResultat.setTextColor(
                    android.graphics.Color.parseColor("#E74C3C")
            );
            binding.tvResultatTitre.setText("Raté ! Mauvais diagnostic !");
            binding.tvBonneReponse.setText(
                    "Le bon diagnostic sera révélé à la fin de la partie."
            );
        }
    }

    /** Affiche les noms des gagnants */
    private void afficherGagnants(String texte) {
        binding.tvGagnants.setVisibility(View.VISIBLE);
        binding.tvGagnants.setText(texte);
    }

    /** Affiche les Bons Médecins comme gagnants */
    private void afficherGagnantsBosMedecins() {
        StringBuilder gagnants = new StringBuilder("🏆 Gagnants — Les Bons Médecins :\n");
        for (Joueur j : PartieEnCours.getInstance().getJoueurs()) {
            if (j.isMedecin()) {
                gagnants.append("• ").append(j.getNom()).append("\n");
            }
        }
        afficherGagnants(gagnants.toString().trim());
    }

    /** Affiche les gagnants selon le résultat de victoire */
    private void afficherGagnantsDepuisActifs() {
        StringBuilder gagnants = new StringBuilder("🏆 Gagnants :\n");
        for (Joueur j : PartieEnCours.getInstance().getJoueursActifs()) {
            if (j.isDocMystere() || j.isMauvaisDoc()) {
                gagnants.append("• ").append(j.getNom())
                        .append(" (").append(j.getRole().getNom()).append(")\n");
            }
        }
        afficherGagnants(gagnants.toString().trim());
    }

    /** Naviguer vers la fin de partie */
    private void naviguerFinPartie(boolean docMystereADevine, String bonneReponse) {
        FinPartieFragment fragment = new FinPartieFragment();
        Bundle args = new Bundle();
        args.putBoolean("docMystereADevine", docMystereADevine);
        args.putString("bonneReponse", bonneReponse);
        fragment.setArguments(args);
        ((MainActivity) requireActivity()).replaceFragment(fragment, false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}