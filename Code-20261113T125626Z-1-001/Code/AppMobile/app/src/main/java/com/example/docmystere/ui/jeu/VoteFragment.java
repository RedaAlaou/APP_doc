package com.example.docmystere.ui.jeu;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.docmystere.R;
import com.docmystere.databinding.FragmentVoteBinding;
import com.example.docmystere.injection.ViewModelFactory;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.viewmodel.JeuViewModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fragment de vote — chaque joueur vote à son tour (privé).
 * Flux :
 *   1. Joueur N prend le téléphone → choisit qui éliminer → vote
 *   2. Après tous les votes → compter → éliminer → calculer scores → révélation
 *
 * Scores :
 *   - Bon Médecin qui vote pour l'imposteur/mauvais doc → +5
 *   - Mauvais vote → +0
 *   - Imposteur/Mauvais Doc survivant → +5 (après élimination)
 *
 * Couleurs bouton :
 *   - Bouton corail désactivé tant qu'aucun joueur n'est choisi
 */
public class VoteFragment extends Fragment {

    private FragmentVoteBinding binding;
    private JeuViewModel        viewModel;

    private List<Joueur> joueursActifs;
    private int          indexVoteurCourant  = 0;
    private Joueur       candidatSelectionne = null;

    // Comptage pour déterminer l'éliminé
    private final Map<Joueur, Integer> voteCounts       = new HashMap<>();
    // Votes individuels pour le calcul des scores
    private final Map<Joueur, Joueur>  votesIndividuels = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentVoteBinding.inflate(inflater, container, false);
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

        joueursActifs = PartieEnCours.getInstance().getJoueursActifs();

        // Initialiser les votes à 0 pour chaque joueur
        for (Joueur j : joueursActifs) {
            voteCounts.put(j, 0);
        }

        // Écran recréé (rotation, mode sombre…) → restaurer les votes déjà saisis
        if (savedInstanceState != null) {
            restaurerVotes(savedInstanceState);
        }

        afficherVoteurCourant();

        // Bouton désactivé au départ — couleur orange par défaut
        binding.btnVoter.setEnabled(false);
        binding.btnVoter.setOnClickListener(v -> enregistrerVoteEtContinuer());
    }

    /**
     * Affiche l'écran de vote pour le joueur courant.
     * Charge l'avatar du voteur et réinitialise la sélection.
     */
    private void afficherVoteurCourant() {
        Joueur voteur = joueursActifs.get(indexVoteurCourant);

        // Afficher le nom du voteur
        binding.tvVotant.setText(voteur.getNom() + ", à toi de voter");
        com.example.docmystere.ui.common.Anim.slideUp(binding.layoutVotant, 0);
        binding.ivAvatarVotant.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                com.example.docmystere.ui.common.Avatars.couleur(voteur.getNom())));

        // Afficher la progression
        binding.tvProgression.setText(
                (indexVoteurCourant + 1) + " / " + joueursActifs.size()
        );

        // Charger l'avatar du voteur depuis res/drawable
        if (voteur.getAvatar() != null) {
            int resId = requireContext().getResources().getIdentifier(
                    voteur.getAvatar().getImageRes(),
                    "drawable",
                    requireContext().getPackageName()
            );
            if (resId != 0) {
                binding.ivAvatarVotant.setImageResource(resId);
            } else {
                // Fallback si l'avatar n'est pas trouvé
                binding.ivAvatarVotant.setImageResource(R.drawable.ic_logo_docmystere);
            }
        } else {
            // Pas d'avatar assigné — logo par défaut
            binding.ivAvatarVotant.setImageResource(R.drawable.ic_logo_docmystere);
        }

        // Réinitialiser la sélection
        candidatSelectionne = null;

        // Bouton orange par défaut — pas encore de sélection
        binding.btnVoter.setEnabled(false);
        binding.btnVoter.setText("Voter");

        // Grille des joueurs à voter
        binding.rvJoueursVote.setLayoutManager(
                new GridLayoutManager(requireContext(), 3)
        );

        VoteAdapter adapter = new VoteAdapter(joueursActifs, joueur -> {
            // Un candidat est sélectionné → bouton rouge et actif
            candidatSelectionne = joueur;
            binding.btnVoter.setEnabled(true);
            binding.btnVoter.setText("Je vote contre " + joueur.getNom());
            com.example.docmystere.ui.common.Anim.popIn(binding.btnVoter, 0);
        });
        binding.rvJoueursVote.setItemAnimator(null); // garder l'estompage des non-choisis
        binding.rvJoueursVote.setAdapter(adapter);
    }

    /**
     * Enregistre le vote et passe au joueur suivant.
     * Si tous ont voté → compter, calculer scores, naviguer vers révélation.
     */
    private void enregistrerVoteEtContinuer() {
        if (candidatSelectionne == null) return;

        Joueur voteur = joueursActifs.get(indexVoteurCourant);

        // Enregistrer le vote individuel (pour les scores)
        votesIndividuels.put(voteur, candidatSelectionne);

        // Incrémenter le compteur du candidat voté
        int compteur = voteCounts.getOrDefault(candidatSelectionne, 0);
        voteCounts.put(candidatSelectionne, compteur + 1);

        indexVoteurCourant++;

        if (indexVoteurCourant >= joueursActifs.size()) {
            // Tous ont voté → déterminer l'éliminé
            Joueur elimine = viewModel.compterVotesEtEliminer(voteCounts);

            // Calculer les scores APRÈS élimination
            viewModel.calculerScores(votesIndividuels, elimine);

            // Naviguer vers la révélation
            RevelationFragment fragment = RevelationFragment.newInstance(
                    elimine.getNom(),
                    elimine.getRole() != null ? elimine.getRole().getNom() : ""
            );
            ((MainActivity) requireActivity()).replaceFragment(fragment, false);

        } else {
            // Joueur suivant
            afficherVoteurCourant();
        }
    }

    // ===================================================
    // SAUVEGARDE / RESTAURATION DES VOTES
    // Les noms des joueurs sont uniques → on sauvegarde par nom.
    // ===================================================
    private static final String KEY_INDEX   = "indexVoteur";
    private static final String KEY_VOTEURS = "voteurs";
    private static final String KEY_CIBLES  = "cibles";

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        java.util.ArrayList<String> voteurs = new java.util.ArrayList<>();
        java.util.ArrayList<String> cibles  = new java.util.ArrayList<>();
        for (Map.Entry<Joueur, Joueur> e : votesIndividuels.entrySet()) {
            voteurs.add(e.getKey().getNom());
            cibles.add(e.getValue().getNom());
        }
        outState.putInt(KEY_INDEX, indexVoteurCourant);
        outState.putStringArrayList(KEY_VOTEURS, voteurs);
        outState.putStringArrayList(KEY_CIBLES, cibles);
    }

    private void restaurerVotes(@NonNull Bundle state) {
        java.util.ArrayList<String> voteurs = state.getStringArrayList(KEY_VOTEURS);
        java.util.ArrayList<String> cibles  = state.getStringArrayList(KEY_CIBLES);
        if (voteurs == null || cibles == null || voteurs.size() != cibles.size()) return;

        for (int i = 0; i < voteurs.size(); i++) {
            Joueur voteur = trouverParNom(voteurs.get(i));
            Joueur cible  = trouverParNom(cibles.get(i));
            if (voteur == null || cible == null) continue;
            votesIndividuels.put(voteur, cible);
            voteCounts.put(cible, voteCounts.getOrDefault(cible, 0) + 1);
        }
        int index = state.getInt(KEY_INDEX, 0);
        if (index >= 0 && index < joueursActifs.size()) indexVoteurCourant = index;
    }

    private Joueur trouverParNom(String nom) {
        for (Joueur j : joueursActifs) if (j.getNom().equals(nom)) return j;
        return null;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}