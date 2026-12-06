package com.example.docmystere.ui.jeu;

import android.animation.ObjectAnimator;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.docmystere.R;
import com.docmystere.databinding.FragmentAttributionRoleBinding;
import com.example.docmystere.injection.ViewModelFactory;
import com.example.docmystere.model.CartePathologie;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.ui.common.Anim;
import com.example.docmystere.ui.common.Avatars;
import com.example.docmystere.viewmodel.JeuViewModel;

import java.util.List;

/**
 * Attribution des rôles — écran pensé comme une affiche bien faite :
 * le joueur doit comprendre son rôle en 2 secondes.
 *
 * État 1 (layout_avant_role) : « Roushdat, prends le téléphone » + bouton Voir mon rôle.
 * État 2 (layout_apres_role) : bandeau + pastille du rôle + DIAGNOSTIC EN TRÈS GROS
 *                              + une phrase de mission + bouton « Cacher et passer ».
 * Les informations secondaires (définition, signes, catégorie) sont repliées
 * derrière le bouton « Voir la fiche ».
 */
public class AttributionRoleFragment extends Fragment {

    private FragmentAttributionRoleBinding binding;
    private JeuViewModel viewModel;
    private int indexCourant = 0;
    private boolean pret = false;

    private ObjectAnimator animRayons;
    private ObjectAnimator animBouton;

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
                requireActivity().getApplication());
        viewModel = new ViewModelProvider(requireActivity(), factory).get(JeuViewModel.class);

        // État initial — passage du téléphone, rôle caché
        binding.layoutAvantRole.setVisibility(View.VISIBLE);
        binding.layoutApresRole.setVisibility(View.GONE);
        binding.btnVoirRole.setVisibility(View.GONE);
        binding.tvNomJoueur.setText("Mélange des rôles…");
        binding.tvConsigne.setVisibility(View.INVISIBLE);
        binding.tvProgression.setVisibility(View.INVISIBLE);

        Anim.demarrerAvd(binding.ivDeco);
        Anim.demarrerAvd(binding.ivMascotte);
        Anim.flotter(binding.ivMascotte, 5, 1800);
        Anim.effetAppui(binding.btnVoirRole, binding.btnSuivant, binding.btnFiche);

        // Lancer l'attribution (mélange + rôles + carte du Mauvais Docteur).
        // Appelé AVANT observe : remet rolesAttribues à false, sinon la valeur
        // « true » de la manche précédente déclencherait l'affichage trop tôt.
        viewModel.attribuerRolesEtDemarrer();

        // Les rôles sont prêts → afficher le premier joueur
        viewModel.rolesAttribues.observe(getViewLifecycleOwner(), ok -> {
            if (Boolean.TRUE.equals(ok) && !pret) {
                pret = true;
                viewModel.demarrerAttribution();
                PartieEnCours.getInstance().marquerDebut();
                afficherJoueur(indexCourant);
            }
        });

        binding.btnVoirRole.setOnClickListener(v -> {
            List<Joueur> joueurs = PartieEnCours.getInstance().getJoueurs();
            if (indexCourant < joueurs.size()) afficherRole(joueurs.get(indexCourant));
        });

        binding.btnFiche.setOnClickListener(v -> basculerFiche());

        // « Cacher et passer » → joueur suivant ou phase de questions
        binding.btnSuivant.setOnClickListener(v -> {
            indexCourant++;
            viewModel.joueurSuivantAttribution();

            List<Joueur> joueurs = PartieEnCours.getInstance().getJoueurs();
            if (indexCourant >= joueurs.size()) {
                ((MainActivity) requireActivity())
                        .replaceFragment(new PhaseQuestionsFragment(), false);
            } else {
                afficherJoueur(indexCourant);
            }
        });
    }

    // =========================================================
    // ÉTAT 1 — passer le téléphone
    // =========================================================
    private void afficherJoueur(int index) {
        List<Joueur> joueurs = PartieEnCours.getInstance().getJoueurs();
        if (index >= joueurs.size()) return;
        Joueur joueur = joueurs.get(index);

        arreterAnimationsRole();
        binding.layoutApresRole.setVisibility(View.GONE);
        binding.layoutAvantRole.setVisibility(View.VISIBLE);

        binding.tvProgression.setVisibility(View.VISIBLE);
        binding.tvProgression.setText("Joueur " + (index + 1) + " / " + joueurs.size());
        binding.tvNomJoueur.setText(joueur.getNom());
        binding.tvConsigne.setVisibility(View.VISIBLE);

        Avatars.afficher(binding.ivAvatarJoueur, joueur);
        binding.ivAvatarJoueur.setBackgroundTintList(
                ColorStateList.valueOf(Avatars.couleur(joueur.getNom())));

        binding.btnVoirRole.setVisibility(View.VISIBLE);

        Anim.popIn(binding.ivAvatarJoueur, 0);
        Anim.popIn(binding.tvNomJoueur, 80);
        Anim.slideUp(binding.tvConsigne, 160);
        Anim.slideUp(binding.btnVoirRole, 240);
        if (animBouton != null) animBouton.cancel();
        animBouton = Anim.respirer(binding.btnVoirRole);
    }

    // =========================================================
    // ÉTAT 2 — l'affiche du rôle
    // =========================================================
    private void afficherRole(Joueur joueur) {
        if (animBouton != null) { animBouton.cancel(); animBouton = null; }
        binding.btnVoirRole.setScaleX(1f);
        binding.btnVoirRole.setScaleY(1f);

        binding.layoutAvantRole.setVisibility(View.GONE);
        binding.layoutApresRole.setVisibility(View.VISIBLE);
        binding.scrollRole.scrollTo(0, 0);
        binding.layoutFiche.setVisibility(View.GONE);
        binding.btnFiche.setText("Voir la fiche");

        PartieEnCours partie = PartieEnCours.getInstance();
        binding.tvBandeau.setText(joueur.getNom() + ", voici ton rôle…");

        if (joueur.isDocMystere()) {
            appliquerTheme(R.color.role_mystere, R.color.role_mystere_light, R.drawable.ic_role_mystere);
            binding.tvRoleNom.setText("Doc Mystère");
            binding.tvLabelDiag.setText("Le mot mystère");
            binding.ivMystere.setVisibility(View.VISIBLE);
            binding.tvDiagnostic.setText("Tu ne l'as pas !");
            binding.tvDiagnostic.setTextSize(34);
            binding.tvMission.setText("Écoute les indices, bluffe… et devine le diagnostic !");
            binding.btnFiche.setVisibility(View.GONE);
            Anim.demarrerAvd(binding.ivMystere);

        } else if (joueur.isMauvaisDoc()) {
            appliquerTheme(R.color.role_mauvais, R.color.role_mauvais_light, R.drawable.ic_role_mauvais);
            binding.tvRoleNom.setText("Mauvais Docteur");
            binding.tvLabelDiag.setText("Ton faux diagnostic");
            binding.ivMystere.setVisibility(View.GONE);
            CartePathologie carte = partie.getCarteMauvaisDoc();
            afficherDiagnostic(carte);
            binding.tvMission.setText("Ce diagnostic est FAUX. Bluffe et devine le vrai !");

        } else {
            appliquerTheme(R.color.role_bon, R.color.role_bon_light, R.drawable.ic_role_bon);
            binding.tvRoleNom.setText("Bon Docteur");
            binding.tvLabelDiag.setText("Ton diagnostic");
            binding.ivMystere.setVisibility(View.GONE);
            afficherDiagnostic(partie.getCarte());
            binding.tvMission.setText("Donne des indices sans dire le mot. Démasque le Doc Mystère !");
        }

        // Bouton du bas : on cache avant de passer l'appareil
        List<Joueur> joueurs = partie.getJoueurs();
        boolean dernier = indexCourant >= joueurs.size() - 1;
        binding.btnSuivant.setText(dernier
                ? "Cacher et commencer"
                : "Cacher · au tour de " + joueurs.get(indexCourant + 1).getNom());

        // Animations d'entrée + rayons qui tournent
        binding.getRoot().performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        Anim.slideUp(binding.tvBandeau, 0);
        Anim.popIn(binding.layoutChipRole, 120);
        Anim.popIn(binding.layoutAffiche, 220);
        Anim.slideUp(binding.tvMission, 380);
        if (binding.btnFiche.getVisibility() == View.VISIBLE) Anim.slideUp(binding.btnFiche, 440);
        Anim.slideUp(binding.btnSuivant, 500);
        animRayons = Anim.tourner(binding.ivRayons, 40000);
    }

    /** Diagnostic en très gros + remplissage de la fiche repliée. */
    private void afficherDiagnostic(CartePathologie carte) {
        String nom = carte != null && carte.getNom() != null ? carte.getNom() : "Diagnostic inconnu";
        binding.tvDiagnostic.setText(nom);
        binding.tvDiagnostic.setTextSize(taillePourTexte(nom));

        boolean aFiche = false;
        if (carte != null) {
            aFiche |= remplir(binding.panelDefinition, binding.tvDefinition, carte.getDefinition());
            aFiche |= remplir(binding.panelSignes, binding.tvSignes, carte.getSignesCliniques());
            aFiche |= remplir(binding.panelCategorie, binding.tvCategorie, carte.getCategorie());
        }
        binding.btnFiche.setVisibility(aFiche ? View.VISIBLE : View.GONE);
    }

    private boolean remplir(View panel, android.widget.TextView tv, String texte) {
        boolean ok = texte != null && !texte.trim().isEmpty();
        panel.setVisibility(ok ? View.VISIBLE : View.GONE);
        if (ok) tv.setText(texte.trim());
        return ok;
    }

    /** Plus le nom est court, plus il est gros : il doit toujours dominer l'écran. */
    static float taillePourTexte(String texte) {
        int n = texte == null ? 0 : texte.length();
        if (n <= 10) return 54;
        if (n <= 16) return 46;
        if (n <= 24) return 38;
        if (n <= 36) return 32;
        return 27;
    }

    /** Couleurs du rôle : pastille, bord de l'affiche, rayons, fond. */
    private void appliquerTheme(@ColorRes int couleur, @ColorRes int clair, @DrawableRes int badge) {
        int c = ContextCompat.getColor(requireContext(), couleur);
        int l = ContextCompat.getColor(requireContext(), clair);

        binding.layoutChipRole.setBackgroundTintList(ColorStateList.valueOf(c));
        binding.ivBadgeRole.setImageResource(badge);
        binding.ivRayons.setImageTintList(ColorStateList.valueOf(c));
        binding.layoutApresRole.setBackgroundColor(l);
        binding.tvDiagnostic.setTextColor(c == ContextCompat.getColor(requireContext(), R.color.role_bon)
                ? ContextCompat.getColor(requireContext(), R.color.dm_ink) : c);

        GradientDrawable affiche = (GradientDrawable) ContextCompat
                .getDrawable(requireContext(), R.drawable.bg_dm_role_poster).mutate();
        affiche.setStroke((int) (5 * getResources().getDisplayMetrics().density), c);
        binding.layoutAffiche.setBackground(affiche);
    }

    private void basculerFiche() {
        boolean ouvrir = binding.layoutFiche.getVisibility() != View.VISIBLE;
        binding.layoutFiche.setVisibility(ouvrir ? View.VISIBLE : View.GONE);
        binding.btnFiche.setText(ouvrir ? "Masquer la fiche" : "Voir la fiche");
        if (ouvrir) {
            Anim.cascade(binding.layoutFiche, 0, 80);
            binding.scrollRole.post(() ->
                    binding.scrollRole.smoothScrollTo(0, binding.layoutFiche.getTop()));
        }
    }

    private void arreterAnimationsRole() {
        if (animRayons != null) { animRayons.cancel(); animRayons = null; }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        arreterAnimationsRole();
        if (animBouton != null) animBouton.cancel();
        binding = null;
    }
}
