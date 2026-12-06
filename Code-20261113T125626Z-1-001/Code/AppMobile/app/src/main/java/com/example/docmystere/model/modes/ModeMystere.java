package com.example.docmystere.model.modes;

import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.RegleJeu;
import com.example.docmystere.model.Role;

import java.util.ArrayList;
import java.util.List;

/**
 * Mode Mystère Diagnostique.
 * 1 Doc Mystère caché parmi les Médecins.
 *
 * Victoire Médecins :
 *   - Doc Mystère éliminé ET ne devine pas le bon diagnostic
 *
 * Victoire Doc Mystère :
 *   - Devine le bon diagnostic après élimination
 *   - OU il reste 2 joueurs et Doc Mystère est toujours actif
 */
public class ModeMystere extends ModeJeu {

    public ModeMystere() {
        super("Mystère Diagnostique",
                new RegleJeu("Un imposteur sans diagnostic.", 3, 12));
    }

    @Override
    public void demarrer(PartieEnCours partie) {
        List<Joueur> joueurs = partie.getJoueurs();
        int nb = joueurs.size();

        List<Role> roles = new ArrayList<>();
        roles.add(new Role(1, Role.DOC_MYSTERE, false, 1));
        roles.add(new Role(2, Role.MEDECIN,     true,  nb - 1));

        attribuerRoles(joueurs, roles);
        partie.setPhases(genererPhases(joueurs, false));
    }

    @Override
    public boolean verifierVictoire(PartieEnCours partie) {
        List<Joueur> actifs = partie.getJoueursActifs();

        // Condition : 2 joueurs restants avec Doc Mystère encore actif → Doc Mystère gagne
        if (actifs.size() <= 2) {
            boolean docMystereActif = false;
            for (Joueur j : actifs) {
                if (j.isDocMystere()) { docMystereActif = true; break; }
            }
            if (docMystereActif) {
                // Doc Mystère a survécu — il gagne
                partie.setResultatVictoire("doc_mystere");
                return true;
            }
        }

        return false;
    }
}