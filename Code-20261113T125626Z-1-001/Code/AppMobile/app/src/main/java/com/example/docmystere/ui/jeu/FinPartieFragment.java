package com.example.docmystere.ui.jeu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.docmystere.R;
import com.docmystere.databinding.FragmentFinPartieBinding;
import com.example.docmystere.data.repository.HistoriqueRepository;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.Session;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.ui.common.Anim;
import com.example.docmystere.ui.common.Dialogues;
import com.example.docmystere.ui.configuration.SaisieJoueursFragment;

import java.util.List;

/**
 * Fin de manche.
 *
 *  - Enregistre automatiquement la partie (historique de thèse) et ajoute
 *    les points au championnat de la session — une seule fois.
 *  - Deux classements : « Cette manche » et « Championnat » (cumul).
 *  - Nouvelle manche avec les mêmes joueurs, voir le bon diagnostic,
 *    ou nouveau groupe (remise à zéro de la session).
 */
public class FinPartieFragment extends Fragment {

    private FragmentFinPartieBinding binding;
    private final ClassementAdapter adapter = new ClassementAdapter();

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
        PartieEnCours partie = PartieEnCours.getInstance();
        Session session = Session.get(requireContext());

        // Sauvegarde automatique (sans effet si déjà faite)
        List<String> gagnants = new HistoriqueRepository(requireContext()).enregistrerFinDePartie();

        binding.tvResultat.setText(messageResultat(partie.getResultatVictoire(), gagnants));
        int manches = session.getManchesJouees();
        binding.tvTitreClassement.setText(manches > 1 ? "Manche " + manches : "Classement");

        // Classements
        binding.rvClassement.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvClassement.setAdapter(adapter);
        adapter.setManche(partie.getClassement());
        binding.toggleClassement.addOnButtonCheckedListener((g, id, coche) -> {
            if (!coche) return;
            if (id == R.id.btn_onglet_championnat) adapter.setChampionnat(session.classement());
            else adapter.setManche(partie.getClassement());
        });

        // Boutons
        binding.btnNouvelleManche.setOnClickListener(v -> nouvelleManche());
        binding.btnNouvellePartie.setOnClickListener(v ->
                MainActivity.get(this).replaceFragment(new CartePathologieFragment(), true));
        binding.btnNouvelleSession.setOnClickListener(v -> Dialogues.confirmer(requireContext(),
                "Nouveau groupe ?",
                "Le championnat repart à zéro et la liste des joueurs est vidée. "
                        + "Les parties déjà jouées restent dans l'historique.",
                "Nouveau groupe", () -> {
                    Session.get(requireContext()).nouvelleSession();
                    PartieEnCours.getInstance().reset();
                    MainActivity.get(this).retourAccueilPuis(null);
                }));

        animer();
    }

    private static String messageResultat(String resultat, List<String> gagnants) {
        String camp;
        if ("doc_mystere".equals(resultat))                     camp = "Le Doc Mystère a gagné !";
        else if ("mauvais_doc".equals(resultat))                camp = "Le Mauvais Docteur a gagné !";
        else if ("doc_mystere_et_mauvais_doc".equals(resultat)) camp = "Les imposteurs ont gagné !";
        else if ("medecins".equals(resultat))                   camp = "Les Bons Docteurs ont gagné !";
        else                                                    camp = "Partie terminée !";
        if (gagnants.isEmpty()) return camp;
        return camp + "\nMeilleur score : " + String.join(", ", gagnants);
    }

    /** Relance une manche avec les mêmes joueurs (modifiables) et le même chapitre. */
    private void nouvelleManche() {
        PartieEnCours partie = PartieEnCours.getInstance();
        int specialiteId = partie.getSpecialiteId();
        String specialiteNom = partie.getSpecialiteNom();
        partie.preparerNouvelleManche();
        MainActivity.get(this).retourAccueilPuis(
                SaisieJoueursFragment.newInstance(specialiteId, specialiteNom));
    }

    private void animer() {
        Anim.demarrerAvd(binding.ivTrophee);
        Anim.popIn(binding.ivTrophee, 0);
        Anim.tourner(binding.ivRayons, 40000);
        Anim.slideUp(binding.tvTitreClassement, 100);
        Anim.slideUp(binding.tvResultat, 180);
        Anim.slideUp(binding.toggleClassement, 260);
        Anim.slideUp(binding.btnNouvelleManche, 500);
        Anim.respirer(binding.btnNouvelleManche);
        Anim.effetAppui(binding.btnNouvelleManche, binding.btnNouvellePartie,
                binding.btnNouvelleSession);
        binding.confettis.post(() -> { if (binding != null) binding.confettis.lancer(); });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
