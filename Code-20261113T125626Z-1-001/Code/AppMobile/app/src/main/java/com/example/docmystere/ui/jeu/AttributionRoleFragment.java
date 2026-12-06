package com.example.docmystere.ui.jeu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.docmystere.databinding.FragmentAttributionRoleBinding;
import com.example.docmystere.injection.ViewModelFactory;
import com.example.docmystere.model.CartePathologie;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.viewmodel.JeuViewModel;

import java.util.List;

/**
 * Fragment d'attribution des rôles.
 * Déclenche le mélange et l'assignation des rôles au démarrage.
 * Chaque joueur prend le téléphone, voit son rôle et son diagnostic,
 * puis passe au suivant.
 *
 * 2 états visuels :
 *   État 1 (layout_avant_role)  → fond sombre + détective + bouton "Voir mon rôle"
 *   État 2 (layout_apres_role)  → fond clair + contenu selon le rôle
 *
 * Rôles :
 *   Bon Docteur  → titre + carte médicale + alerte verte
 *   Mauvais Doc  → titre + carte différentielle + alerte rouge
 *   Doc Mystère  → titre CACHÉ + message spécifique sans carte
 */
public class AttributionRoleFragment extends Fragment {

    private FragmentAttributionRoleBinding binding;
    private JeuViewModel viewModel;
    private int indexCourant = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAttributionRoleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = ViewModelFactory.getInstance(
                requireActivity().getApplication()
        );
        viewModel = new ViewModelProvider(requireActivity(), factory)
                .get(JeuViewModel.class);

        // État initial — écran sombre visible, écran rôle caché
        binding.layoutAvantRole.setVisibility(View.VISIBLE);
        binding.layoutApresRole.setVisibility(View.GONE);
        binding.btnVoirRole.setVisibility(View.GONE);
        binding.tvNomJoueur.setText("Attribution des rôles...");

        // Observer quand les rôles sont prêts
        viewModel.rolesAttribues.observe(getViewLifecycleOwner(), pret -> {
            if (Boolean.TRUE.equals(pret)) {
                viewModel.demarrerAttribution();
                List<Joueur> joueurs = PartieEnCours.getInstance().getJoueurs();
                afficherJoueur(joueurs, indexCourant);
            }
        });

        // Déclencher l'attribution des rôles
        viewModel.attribuerRolesEtDemarrer();

        // Bouton "Voir mon rôle" → passer à l'état 2
        binding.btnVoirRole.setOnClickListener(v -> {
            List<Joueur> joueurs = PartieEnCours.getInstance().getJoueurs();
            afficherRole(joueurs.get(indexCourant));
        });

        // Bouton "Prêt" → joueur suivant ou phase questions
        binding.btnSuivant.setOnClickListener(v -> {
            indexCourant++;
            viewModel.joueurSuivantAttribution();

            List<Joueur> joueurs = PartieEnCours.getInstance().getJoueurs();
            if (indexCourant >= joueurs.size()) {
                // Tous les joueurs ont vu leur rôle → phase de questions
                ((MainActivity) requireActivity())
                        .replaceFragment(new PhaseQuestionsFragment(), false);
            } else {
                // Joueur suivant → retour à l'état 1
                afficherJoueur(joueurs, indexCourant);
            }
        });
    }

    /**
     * État 1 — Écran sombre avec nom du joueur.
     * Le rôle est caché jusqu'au clic sur "Voir mon rôle".
     */
    private void afficherJoueur(List<Joueur> joueurs, int index) {
        Joueur joueur = joueurs.get(index);

        // Retour à l'état 1 — fond sombre + détective
        binding.layoutAvantRole.setVisibility(View.VISIBLE);
        binding.layoutApresRole.setVisibility(View.GONE);

        // Afficher le nom du joueur
        binding.tvNomJoueur.setText("Bonjour " + joueur.getNom() + " 👋");
        binding.btnVoirRole.setVisibility(View.VISIBLE);
    }

    /**
     * État 2 — Écran clair avec contenu selon le rôle.
     * Bon Docteur  → titre visible + carte + alerte verte
     * Mauvais Doc  → titre visible + carte + alerte rouge
     * Doc Mystère  → titre CACHÉ + message spécifique
     */
    private void afficherRole(Joueur joueur) {

        // Passer à l'état 2 — fond clair
        binding.layoutAvantRole.setVisibility(View.GONE);
        binding.layoutApresRole.setVisibility(View.VISIBLE);

        // Cacher tous les layouts par défaut
        binding.layoutTitreCarte.setVisibility(View.GONE);
        binding.layoutCarte.setVisibility(View.GONE);
        binding.layoutDocMystere.setVisibility(View.GONE);
        binding.layoutMauvaisDoc.setVisibility(View.GONE);
        binding.layoutBonDocteur.setVisibility(View.GONE);

        PartieEnCours partie = PartieEnCours.getInstance();

        if (joueur.isDocMystere()) {
            // ===== DOC MYSTÈRE =====
            // Titre et logo cachés — l'imposteur ne doit pas voir le diagnostic
            binding.layoutTitreCarte.setVisibility(View.GONE);
            binding.layoutDocMystere.setVisibility(View.VISIBLE);
            binding.tvNomMystere.setText("Bonjour " + joueur.getNom() + ",");
            binding.tvDescriptionRole.setText(
                    "❌  Vous ne détenez pas le mot mystère que possèdent les autres joueurs.\n\n" +
                            "🎯  Votre mission est double :\n\n" +
                            "1. Deviner le mot mystère à partir des indices donnés par les autres.\n\n" +
                            "2. Ne surtout pas éveiller les soupçons : faites croire que vous êtes, " +
                            "vous aussi, dans le secret.\n\n" +
                            "💡  Chaque mot, chaque indice, chaque réaction compte. Observez, " +
                            "improvisez, adaptez-vous. Votre capacité à bluffer et à raisonner " +
                            "sera mise à l'épreuve."
            );

        } else if (joueur.isMauvaisDoc()) {
            // ===== MAUVAIS DOCTEUR =====
            // Titre visible + carte différentielle + alerte rouge
            binding.layoutTitreCarte.setVisibility(View.VISIBLE);
            binding.layoutMauvaisDoc.setVisibility(View.VISIBLE);
            afficherCarte(partie.getCarteMauvaisDoc());

        } else {
            // ===== BON DOCTEUR =====
            // Titre visible + vraie carte + alerte verte
            binding.layoutTitreCarte.setVisibility(View.VISIBLE);
            binding.layoutBonDocteur.setVisibility(View.VISIBLE);
            afficherCarte(partie.getCarte());
        }
    }

    /**
     * Remplit le résumé de la carte médicale.
     * Utilisé pour Bon Docteur et Mauvais Docteur.
     */
    private void afficherCarte(CartePathologie carte) {
        if (carte == null) {
            binding.layoutCarte.setVisibility(View.GONE);
            return;
        }

        binding.layoutCarte.setVisibility(View.VISIBLE);

        // Nom de la pathologie en titre
        binding.tvCarteNom.setText(carte.getNom());

        // Catégorie
        binding.tvCarteCategorie.setText(
                "Catégorie: " + nullSafe(carte.getCategorie())
        );

        // Appareil
        binding.tvCarteAppareil.setText(nullSafe(carte.getAppareil()));

        // Localisation
        binding.tvCarteLocalisation.setText(nullSafe(carte.getLocalisation()));

        // Fonction
        binding.tvCarteFonction.setText(nullSafe(carte.getFonction()));

        // Signes cliniques
        binding.tvCarteSignes.setText(nullSafe(carte.getSignesCliniques()));
    }

    /** Retourne une chaîne vide si null */
    private String nullSafe(String s) {
        return s != null ? s : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}