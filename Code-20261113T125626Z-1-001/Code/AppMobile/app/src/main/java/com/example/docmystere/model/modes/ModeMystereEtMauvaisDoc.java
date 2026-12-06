package com.example.docmystere.model.modes;

import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.RegleJeu;
import com.example.docmystere.model.Role;

import java.util.ArrayList;
import java.util.List;

/**
 * Mode Mystère + Mauvais Docteur.
 * 1 Doc Mystère + 1 Mauvais Docteur (diagnostic erroné).
 *
 * Victoire Bons Docteurs :
 *   - Doc Mystère ET Mauvais Docteur tous deux éliminés
 *
 * Victoire Imposteur/Mauvais Docteur :
 *   - Doc Mystère devine le bon diagnostic
 *   - OU exactement 2 joueurs restants avec au moins un mauvais joueur :
 *       BM + I  → Doc Mystère gagne
 *       BM + MD → Mauvais Docteur gagne
 *       I  + MD → les deux mauvais gagnent ensemble
 */
public class ModeMystereEtMauvaisDoc extends ModeJeu {

    public ModeMystereEtMauvaisDoc() {
        super("Mystère & Mauvais Docteur",
                new RegleJeu("Un imposteur et un docteur avec un diagnostic erroné.", 4, 12));
    }

    @Override
    public void demarrer(PartieEnCours partie) {
        List<Joueur> joueurs = partie.getJoueurs();
        int nb = joueurs.size();

        List<Role> roles = new ArrayList<>();
        roles.add(new Role(1, Role.DOC_MYSTERE, false, 1));
        roles.add(new Role(3, Role.MAUVAIS_DOC, true,  1));
        roles.add(new Role(2, Role.MEDECIN,     true,  nb - 2));

        attribuerRoles(joueurs, roles);
        partie.setPhases(genererPhases(joueurs, false));
    }

    @Override
    public boolean verifierVictoire(PartieEnCours partie) {
        List<Joueur> tous   = partie.getJoueurs();
        List<Joueur> actifs = partie.getJoueursActifs();

        // Condition 1 : Doc Mystère ET Mauvais Docteur tous deux éliminés → Bons Docteurs gagnent
        boolean docMystereElimine = false;
        boolean mauvaisDocElimine = false;
        for (Joueur j : tous) {
            if (j.isDocMystere() && j.isElimine()) docMystereElimine = true;
            if (j.isMauvaisDoc() && j.isElimine()) mauvaisDocElimine = true;
        }
        if (docMystereElimine && mauvaisDocElimine) {
            // Les deux imposteurs éliminés → Bons Docteurs gagnent
            partie.setResultatVictoire("medecins");
            return true;
        }

        // Condition 2 : Exactement 2 joueurs restants → détecter qui gagne
        if (actifs.size() == 2) {
            boolean docMysterePresent = false;
            boolean mauvaisDocPresent = false;
            for (Joueur j : actifs) {
                if (j.isDocMystere()) docMysterePresent = true;
                if (j.isMauvaisDoc()) mauvaisDocPresent = true;
            }

            if (docMysterePresent && mauvaisDocPresent) {
                // Les deux mauvais joueurs ont survécu → ils gagnent ensemble
                partie.setResultatVictoire("doc_mystere_et_mauvais_doc");
                return true;
            } else if (docMysterePresent) {
                // Seul le Doc Mystère a survécu → il gagne
                partie.setResultatVictoire("doc_mystere");
                return true;
            } else if (mauvaisDocPresent) {
                // Seul le Mauvais Docteur a survécu → il gagne
                partie.setResultatVictoire("mauvais_doc");
                return true;
            }
        }

        return false;
    }
}