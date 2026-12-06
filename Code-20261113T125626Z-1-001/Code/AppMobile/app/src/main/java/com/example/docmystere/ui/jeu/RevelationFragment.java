package com.example.docmystere.ui.jeu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.docmystere.databinding.FragmentRevelationBinding;
import com.example.docmystere.injection.ViewModelFactory;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.Role;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.viewmodel.JeuViewModel;

import java.util.List;

/**
 * Fragment de révélation du rôle de l'éliminé.
 *
 * Doc Mystère éliminé     → ActionSpecialeFragment (devinette)
 * Mauvais Docteur éliminé → vérifie si 2 joueurs restants dont Doc Mystère → FIN
 *                        → sinon continue si imposteur actif
 *                        → sinon FIN (les deux éliminés)
 * Bon Médecin éliminé     → vérifie condition victoire ou retour questions
 *
 * Chaque cas affiche la règle de jeu correspondante.
 *
 * IMPORTANT : utilise regenererPhases() et non demarrer()
 * pour éviter de réassigner les rôles en cours de partie.
 */
public class RevelationFragment extends Fragment {

    private static final String ARG_NOM_ELIMINE = "nomElimine";
    private static final String ARG_ROLE        = "role";

    private FragmentRevelationBinding binding;
    private JeuViewModel viewModel;

    public static RevelationFragment newInstance(String nomElimine, String role) {
        RevelationFragment f = new RevelationFragment();
        Bundle args = new Bundle();
        args.putString(ARG_NOM_ELIMINE, nomElimine);
        args.putString(ARG_ROLE, role);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRevelationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String nomElimine = getArguments() != null
                ? getArguments().getString(ARG_NOM_ELIMINE, "") : "";
        String role = getArguments() != null
                ? getArguments().getString(ARG_ROLE, "") : "";

        ViewModelFactory factory = ViewModelFactory.getInstance(
                requireActivity().getApplication()
        );
        viewModel = new ViewModelProvider(requireActivity(), factory)
                .get(JeuViewModel.class);

        // Message d'élimination affiché dans tous les cas
        String messageElimination = nomElimine + " est éliminé.\nSon rôle : " + role;

        if (viewModel.estDocMystereElimine()) {
            // ===== DOC MYSTÈRE ÉLIMINÉ =====
            // Icône verte — bon choix
            binding.tvIconeResultat.setText("✓");
            binding.tvIconeResultat.setTextColor(
                    android.graphics.Color.parseColor("#2ECC71")
            );
            binding.tvTitreRevelation.setText("BON CHOIX !");
            binding.tvRole.setText(messageElimination);
            binding.tvMessage.setText(
                    nomElimine + " ignorait le diagnostic.\n" +
                            "Il a encore une chance de se sauver !\n\n" +
                            "📋 Règle : Le Doc Mystère n'a pas accès au diagnostic. " +
                            "Les médecins gagnent s'ils l'éliminent avant qu'il devine le mot mystère. " +
                            "Mais attention — il a encore une dernière chance de deviner !"
            );
            binding.btnContinuer.setText("Dernière chance pour " + nomElimine);
            binding.btnContinuer.setOnClickListener(v ->
                    ((MainActivity) requireActivity())
                            .replaceFragment(
                                    ActionSpecialeFragment.newInstance(nomElimine), false
                            )
            );

        } else if (Role.MAUVAIS_DOC.equals(role)) {
            // ===== MAUVAIS DOCTEUR ÉLIMINÉ =====
            // Icône verte — bon vote
            binding.tvIconeResultat.setText("✓");
            binding.tvIconeResultat.setTextColor(
                    android.graphics.Color.parseColor("#2ECC71")
            );
            binding.tvTitreRevelation.setText("Bon vote !");
            binding.tvRole.setText(messageElimination);

            // Vérifier si le Doc Mystère est encore actif
            boolean imposteurActif = false;
            for (Joueur j : PartieEnCours.getInstance().getJoueursActifs()) {
                if (j.isDocMystere()) { imposteurActif = true; break; }
            }

            if (imposteurActif) {
                // Doc Mystère actif — vérifier le nombre de joueurs restants
                List<Joueur> actifs = PartieEnCours.getInstance().getJoueursActifs();

                if (actifs.size() <= 2) {
                    // Il reste 2 joueurs dont le Doc Mystère → il gagne automatiquement
                    PartieEnCours.getInstance().setResultatVictoire("doc_mystere");
                    binding.tvMessage.setText(
                            "Le Doc Mystère a survécu !\n\n" +
                                    "📋 Règle : Quand il reste 2 joueurs dont le Doc Mystère, " +
                                    "il gagne automatiquement car les médecins ne peuvent plus " +
                                    "l'éliminer sans risquer d'éliminer l'un des leurs."
                    );
                    binding.btnContinuer.setText("Voir le classement");
                    binding.btnContinuer.setOnClickListener(v ->
                            ((MainActivity) requireActivity())
                                    .replaceFragment(new FinPartieFragment(), false)
                    );
                } else {
                    // Plus de 2 joueurs restants → continuer la partie
                    binding.tvMessage.setText(
                            "Le Mauvais Docteur a été démasqué !\n" +
                                    "Mais le Doc Mystère est toujours parmi vous...\n\n" +
                                    "📋 Règle : Le Mauvais Docteur avait un faux diagnostic. " +
                                    "Il cherchait à tromper les bons médecins. " +
                                    "Il vous reste maintenant à trouver le Doc Mystère pour gagner !"
                    );
                    binding.btnContinuer.setText("Continuer");
                    binding.btnContinuer.setOnClickListener(v -> {
                        PartieEnCours partie = PartieEnCours.getInstance();
                        partie.getModeJeu().regenererPhases(partie);
                        ((MainActivity) requireActivity())
                                .replaceFragment(
                                        PhaseQuestionsFragment.newInstance(true), false
                                );
                    });
                }
            } else {
                // Les deux imposteurs éliminés → bons docteurs gagnent
                PartieEnCours.getInstance().setResultatVictoire("medecins");
                binding.tvMessage.setText(
                        "Bravo ! Les Bons Docteurs ont éliminé les 2 imposteurs !\n\n" +
                                "📋 Règle : Pour gagner en mode Mystère & Mauvais Docteur, " +
                                "les médecins doivent éliminer à la fois le Doc Mystère " +
                                "ET le Mauvais Docteur. Mission accomplie !"
                );
                binding.btnContinuer.setText("Voir le classement");
                binding.btnContinuer.setOnClickListener(v ->
                        ((MainActivity) requireActivity())
                                .replaceFragment(new FinPartieFragment(), false)
                );
            }

        } else {
            // ===== BON MÉDECIN ÉLIMINÉ =====
            // Icône rouge — mauvais vote
            binding.tvIconeResultat.setText("✗");
            binding.tvIconeResultat.setTextColor(
                    android.graphics.Color.parseColor("#E74C3C")
            );
            binding.tvTitreRevelation.setText("Mauvais vote !");
            binding.tvRole.setText(messageElimination);

            if (viewModel.verifierVictoire()) {
                // Condition de victoire remplie → fin de partie
                String resultat = PartieEnCours.getInstance().getResultatVictoire();

                if ("doc_mystere".equals(resultat)) {
                    // Doc Mystère a survécu et gagne
                    binding.tvMessage.setText(
                            "Le Doc Mystère a survécu !\n\n" +
                                    "📋 Règle : Quand il reste 2 joueurs dont le Doc Mystère, " +
                                    "il gagne automatiquement car les médecins ne peuvent plus " +
                                    "l'éliminer sans risquer d'éliminer l'un des leurs."
                    );
                } else if ("mauvais_doc".equals(resultat)) {
                    // Mauvais Docteur a survécu et gagne
                    binding.tvMessage.setText(
                            "Le Mauvais Docteur a survécu !\n\n" +
                                    "📋 Règle : Quand il reste 2 joueurs dont le Mauvais Docteur, " +
                                    "il gagne automatiquement. Son faux diagnostic a trompé " +
                                    "tout le monde jusqu'au bout !"
                    );
                } else if ("doc_mystere_et_mauvais_doc".equals(resultat)) {
                    // Les deux imposteurs ont gagné ensemble
                    binding.tvMessage.setText(
                            "Le Doc Mystère et le Mauvais Docteur ont survécu ensemble !\n\n" +
                                    "📋 Règle : Quand les 2 derniers joueurs sont les 2 imposteurs, " +
                                    "ils gagnent tous les deux. Ils ont réussi à tromper " +
                                    "tous les bons médecins !"
                    );
                } else {
                    binding.tvMessage.setText("La partie est terminée !");
                }

                binding.btnContinuer.setText("Voir le classement");
                binding.btnContinuer.setOnClickListener(v ->
                        ((MainActivity) requireActivity())
                                .replaceFragment(new FinPartieFragment(), false)
                );
            } else {
                // Continuer le jeu — un innocent a été éliminé
                binding.tvMessage.setText(
                        "Un innocent a été éliminé !\n" +
                                "Le Doc Mystère est toujours parmi vous...\n\n" +
                                "📋 Règle : Vous avez éliminé un bon médecin. " +
                                "Soyez plus vigilants dans vos votes. " +
                                "Observez bien les indices donnés pour trouver le vrai imposteur !"
                );
                binding.btnContinuer.setText("Continuer");
                binding.btnContinuer.setOnClickListener(v -> {
                    PartieEnCours partie = PartieEnCours.getInstance();
                    partie.getModeJeu().regenererPhases(partie);
                    ((MainActivity) requireActivity())
                            .replaceFragment(
                                    PhaseQuestionsFragment.newInstance(true), false
                            );
                });
            }
        }

        habiller(role);
    }

    /**
     * Habillage visuel : coche ou croix animée (SVG), badge du rôle révélé,
     * rayons colorés qui tournent, apparition en cascade.
     */
    private void habiller(String role) {
        boolean bonVote = Role.DOC_MYSTERE.equals(role) || Role.MAUVAIS_DOC.equals(role);
        int couleur = androidx.core.content.ContextCompat.getColor(requireContext(),
                bonVote ? com.docmystere.R.color.role_bon : com.docmystere.R.color.role_mauvais);

        com.example.docmystere.ui.common.Anim.jouerAvd(binding.ivResultat,
                bonVote ? com.docmystere.R.drawable.avd_check : com.docmystere.R.drawable.avd_cross);
        binding.tvTitreRevelation.setTextColor(couleur);
        binding.ivRayons.setImageTintList(android.content.res.ColorStateList.valueOf(couleur));
        com.example.docmystere.ui.common.Anim.tourner(binding.ivRayons, 45000);

        int badge = Role.DOC_MYSTERE.equals(role) ? com.docmystere.R.drawable.ic_role_mystere
                : Role.MAUVAIS_DOC.equals(role) ? com.docmystere.R.drawable.ic_role_mauvais
                : com.docmystere.R.drawable.ic_role_bon;
        binding.ivBadgeRole.setImageResource(badge);

        com.example.docmystere.ui.common.Anim.popIn(binding.tvTitreRevelation, 250);
        com.example.docmystere.ui.common.Anim.popIn(binding.layoutElimine, 400);
        com.example.docmystere.ui.common.Anim.slideUp(binding.tvMessage, 550);
        com.example.docmystere.ui.common.Anim.slideUp(binding.btnContinuer, 650);
        com.example.docmystere.ui.common.Anim.effetAppui(binding.btnContinuer);
        if (!bonVote) binding.getRoot().postDelayed(() -> {
            if (binding != null) com.example.docmystere.ui.common.Anim.secouer(binding.ivResultat);
        }, 700);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}