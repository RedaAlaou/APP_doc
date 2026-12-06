package com.example.docmystere.model.modes;



import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.RegleJeu;
import com.example.docmystere.model.Role;
import com.example.docmystere.model.modes.ModeJeu;

import java.util.ArrayList;
import java.util.List;

/**
 * Mode Défi Tournant.
 * Tournoi en groupes — chaque joueur prend le rôle de Doc Mystère à tour de rôle.
 */
public class ModeDefiTournant extends ModeJeu {

    public ModeDefiTournant() {
        super("Défi Tournant",
                new RegleJeu("Tournoi en groupes.", 3, 12));
    }

    @Override
    public void demarrer(PartieEnCours partie) {
        List<Joueur> joueurs = partie.getJoueurs();
        int nb = joueurs.size();
        int tour = partie.getTour(); // index du joueur qui est Doc Mystère ce tour

        List<Role> roles = new ArrayList<>();
        // Le joueur au tour courant est Doc Mystère
        for (int i = 0; i < nb; i++) {
            if (i == tour % nb) {
                joueurs.get(i).setRole(new Role(1, Role.DOC_MYSTERE, false, 1));
            } else {
                joueurs.get(i).setRole(new Role(2, Role.MEDECIN, true, 1));
            }
        }

        partie.setPhases(genererPhases(joueurs, false));
    }

    @Override
    public boolean verifierVictoire(PartieEnCours partie) {
        // Victoire quand tous les joueurs ont joué le rôle Doc Mystère
        return partie.getTour() >= partie.getJoueurs().size();
    }
}
