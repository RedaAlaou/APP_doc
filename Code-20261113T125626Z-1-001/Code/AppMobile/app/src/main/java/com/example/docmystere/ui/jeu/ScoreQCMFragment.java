package com.example.docmystere.ui.jeu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.docmystere.databinding.FragmentScoreQcmBinding;

/**
 * Fragment de résultats affiché à la fin du mode QCM.
 *
 * Affiche :
 *  - L'avatar et le nom du joueur
 *  - La note normalisée sur scoreFinalMax (défini dans le barème de la spécialité)
 *  - Le score brut obtenu sur le maximum possible
 *  - Un message selon la performance
 *  - Un bouton pour revenir à l'écran précédent
 *
 * Le score est maintenant un float car le barème peut attribuer
 * des points décimaux (ex: 0.75 par bonne réponse).
 */
public class ScoreQCMFragment extends Fragment {

    private static final String ARG_SCORE          = "score";
    private static final String ARG_SCORE_MAX      = "scoreMax";   // ✅ ajouté
    private static final String ARG_TOTAL          = "total";
    private static final String ARG_NIVEAU         = "niveau";
    private static final String ARG_SPECIALITE_ID  = "specialiteId";
    private static final String ARG_SPECIALITE_NOM = "specialiteNom";
    private static final String ARG_AVATAR_RES     = "avatarRes";
    private static final String ARG_NOM_JOUEUR     = "nomJoueur";

    private FragmentScoreQcmBinding binding;

    /**
     * @param score         Score brut obtenu (float — barème décimal possible)
     * @param scoreMax      Score maximum de la spécialité (ex: 20.0)
     * @param total         Nombre total de questions jouées
     * @param niveau        Niveau joué (1, 2 ou 3)
     * @param specialiteId  ID de la spécialité (pour le retour)
     * @param specialiteNom Nom de la spécialité affiché
     * @param avatarRes     Ressource drawable de l'avatar (ex: "avatar_3")
     * @param nomJoueur     Nom saisi par le joueur
     */
    public static ScoreQCMFragment newInstance(float score, float scoreMax, int total,
                                               int niveau, int specialiteId,
                                               String specialiteNom,
                                               String avatarRes, String nomJoueur) {
        ScoreQCMFragment fragment = new ScoreQCMFragment();
        Bundle args = new Bundle();
        args.putFloat(ARG_SCORE,          score);
        args.putFloat(ARG_SCORE_MAX,      scoreMax);
        args.putInt(ARG_TOTAL,            total);
        args.putInt(ARG_NIVEAU,           niveau);
        args.putInt(ARG_SPECIALITE_ID,    specialiteId);
        args.putString(ARG_SPECIALITE_NOM, specialiteNom);
        args.putString(ARG_AVATAR_RES,    avatarRes);
        args.putString(ARG_NOM_JOUEUR,    nomJoueur);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentScoreQcmBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args      = getArguments();
        float  score     = args != null ? args.getFloat(ARG_SCORE,     0f)  : 0f;
        float  scoreMax  = args != null ? args.getFloat(ARG_SCORE_MAX, 20f) : 20f;
        int    total     = args != null ? args.getInt(ARG_TOTAL,       10)  : 10;
        String avatarRes = args != null ? args.getString(ARG_AVATAR_RES, "") : "";
        String nomJoueur = args != null ? args.getString(ARG_NOM_JOUEUR, "") : "";

        // -------------------------------------------------------
        // Avatar
        // -------------------------------------------------------
        if (!avatarRes.isEmpty()) {
            int resId = requireContext().getResources().getIdentifier(
                    avatarRes, "drawable", requireContext().getPackageName()
            );
            if (resId != 0) binding.ivAvatar.setImageResource(resId);
        }

        // Nom du joueur
        binding.tvNomJoueur.setText(nomJoueur);

        // -------------------------------------------------------
        // ✅ Score — utilise le barème de la BDD
        // score    : score brut cumulé (peut être décimal)
        // scoreMax : score_final de la spécialité (ex: 20.0)
        // On arrondit à 2 décimales pour l'affichage
        // -------------------------------------------------------
        float  scoreAffiche = Math.max(0f, Math.min(score, scoreMax));
        String scoreTexte;

        // Afficher sans décimale si le score est entier
        if (scoreAffiche == (int) scoreAffiche) {
            scoreTexte = (int) scoreAffiche + " / " + (int) scoreMax;
        } else {
            scoreTexte = String.format("%.2f", scoreAffiche) + " / " + (int) scoreMax;
        }
        binding.tvScore.setText(scoreTexte);

        // Détail : points bruts sur le nb de questions
        binding.tvNbCorrectes.setText(
                String.format("%.2f", scoreAffiche) + " pts — " + total + " questions"
        );

        // -------------------------------------------------------
        // Message selon la performance (basé sur scoreMax)
        // -------------------------------------------------------
        float pourcentage = (scoreMax > 0) ? (scoreAffiche / scoreMax) * 100f : 0f;

        String message;
        if (pourcentage < 50f) {
            message = "Continuez à vous améliorer, vous pouvez faire mieux ! 💪";
        } else if (pourcentage < 75f) {
            message = "C'est bien, mais vous pouvez faire encore mieux ! 👍";
        } else {
            message = "Bravo ! Excellent travail ! 🎉";
        }
        binding.tvMessage.setText(message);

        // -------------------------------------------------------
        // Bouton retour
        // -------------------------------------------------------
        binding.btnRetour.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}