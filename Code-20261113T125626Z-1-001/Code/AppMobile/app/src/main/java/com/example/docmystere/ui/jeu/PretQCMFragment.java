package com.example.docmystere.ui.jeu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.docmystere.databinding.FragmentPretQcmBinding;
import com.example.docmystere.ui.MainActivity;

/**
 * Fragment intermédiaire avant le lancement du QCM.
 * Affiche "Bonjour [nom]" + "Vous êtes prêt ?"
 * Bouton Commencer → QuestionQCMFragment.
 */
public class PretQCMFragment extends Fragment {

    private static final String ARG_SPECIALITE_ID  = "specialiteId";
    private static final String ARG_SPECIALITE_NOM = "specialiteNom";
    private static final String ARG_NIVEAU         = "niveau";
    private static final String ARG_AVATAR_RES     = "avatarRes";
    private static final String ARG_NOM_JOUEUR     = "nomJoueur";

    private FragmentPretQcmBinding binding;

    public static PretQCMFragment newInstance(int specialiteId, String specialiteNom,
                                              int niveau, String avatarRes, String nomJoueur) {
        PretQCMFragment f = new PretQCMFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SPECIALITE_ID, specialiteId);
        args.putString(ARG_SPECIALITE_NOM, specialiteNom);
        args.putInt(ARG_NIVEAU, niveau);
        args.putString(ARG_AVATAR_RES, avatarRes);
        args.putString(ARG_NOM_JOUEUR, nomJoueur);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPretQcmBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int specialiteId     = getArguments() != null ? getArguments().getInt(ARG_SPECIALITE_ID) : 0;
        String specialiteNom = getArguments() != null ? getArguments().getString(ARG_SPECIALITE_NOM, "") : "";
        int niveau           = getArguments() != null ? getArguments().getInt(ARG_NIVEAU) : 1;
        String avatarRes     = getArguments() != null ? getArguments().getString(ARG_AVATAR_RES, "") : "";
        String nomJoueur     = getArguments() != null ? getArguments().getString(ARG_NOM_JOUEUR, "") : "";

        // Afficher le nom du joueur
        binding.tvNomJoueur.setText("Bonjour " + nomJoueur + " 👋");
        com.example.docmystere.ui.common.Anim.demarrerAvd(binding.ivMascotte);
        com.example.docmystere.ui.common.Anim.popIn(binding.ivMascotte, 100);
        com.example.docmystere.ui.common.Anim.respirer(binding.btnCommencerQcm);

        // Bouton Commencer → lancer le QCM
        binding.btnCommencerQcm.setOnClickListener(v -> {
            QuestionQCMFragment fragment = QuestionQCMFragment.newInstance(
                    specialiteId, specialiteNom, niveau, avatarRes, nomJoueur
            );
            ((MainActivity) requireActivity()).replaceFragment(fragment, false);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}