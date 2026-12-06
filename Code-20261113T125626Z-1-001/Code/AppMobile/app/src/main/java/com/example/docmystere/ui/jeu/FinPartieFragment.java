package com.example.docmystere.ui.jeu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.docmystere.databinding.FragmentFinPartieBinding;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.ui.MainActivity;

import java.util.List;

/**
 * Fragment de fin de partie — Classement.
 * Affiche le résultat, la bonne réponse et le classement des joueurs.
 *
 * Résultats possibles :
 *   "doc_mystere"              → Le Doc Mystère a gagné
 *   "mauvais_doc"              → Le Mauvais Docteur a gagné
 *   "doc_mystere_et_mauvais_doc" → Les deux ont gagné ensemble
 *   "medecins"                 → Les Bons Docteurs ont gagné
 *
 * Bouton → CartePathologieFragment pour voir la carte complète.
 */
public class FinPartieFragment extends Fragment {

    private FragmentFinPartieBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFinPartieBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String bonneReponse = getArguments() != null
                ? getArguments().getString("bonneReponse", "") : "";

        // Message de résultat selon qui a gagné
        String resultat = PartieEnCours.getInstance().getResultatVictoire();

        if ("doc_mystere".equals(resultat)) {
            // Le Doc Mystère a survécu et gagné
            binding.tvResultat.setText("🎭 Le Doc Mystère a gagné !");

        } else if ("mauvais_doc".equals(resultat)) {
            // Le Mauvais Docteur a survécu et gagné
            binding.tvResultat.setText("🩺 Le Mauvais Docteur a gagné !");

        } else if ("doc_mystere_et_mauvais_doc".equals(resultat)) {
            // Les deux mauvais joueurs ont gagné ensemble
            binding.tvResultat.setText("🎭 Le Doc Mystère et le Mauvais Docteur ont gagné !");

        } else if ("medecins".equals(resultat)) {
            // Les Bons Docteurs ont éliminé tous les imposteurs
            binding.tvResultat.setText("🏆 Les Bons Docteurs ont gagné !");

        } else {
            // Cas inconnu ou non défini
            binding.tvResultat.setText("🏁 Partie terminée !");
        }

        // Afficher le bon diagnostic si disponible
       /* if (!bonneReponse.isEmpty()) {
            binding.tvBonneReponse.setVisibility(View.VISIBLE);
            binding.tvBonneReponse.setText("Le diagnostic était : " + bonneReponse);
        }*/

        // Classement des joueurs trié par score décroissant
        List<Joueur> classement = PartieEnCours.getInstance().getClassement();
        binding.rvClassement.setLayoutManager(new LinearLayoutManager(requireContext()));
        ClassementAdapter adapter = new ClassementAdapter(classement);
        binding.rvClassement.setAdapter(adapter);

        // Bouton → voir la carte médicale complète
        binding.btnNouvellePartie.setText("Voir le bon diagnostic");
        binding.btnNouvellePartie.setOnClickListener(v ->
                ((MainActivity) requireActivity())
                        .replaceFragment(new CartePathologieFragment(), false)
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}