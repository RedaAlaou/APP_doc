package com.example.docmystere.model.modes;



import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.model.RegleJeu;
import com.example.docmystere.model.Role;
import com.example.docmystere.model.modes.ModeJeu;

import java.util.ArrayList;
import java.util.List;

/**
 * Mode Diagnostic en Solo.
 * 1 seul joueur répond aux QCM de la carte pathologie.
 * Questions mélangées (shuffle) avant chaque session.
 */
public class ModeDiagnosticSolo extends ModeJeu {

    public ModeDiagnosticSolo() {
        super("Diagnostic en solo",
                new RegleJeu("Résolution de cas en individuel.", 1, 1));
    }

    @Override
    public void demarrer(PartieEnCours partie) {
        List<Joueur> joueurs = partie.getJoueurs();

        // 1 seul joueur — rôle Médecin par défaut
        List<Role> roles = new ArrayList<>();
        roles.add(new Role(2, Role.MEDECIN, true, 1));
        attribuerRoles(joueurs, roles);

        // Pas de phases de questions — mode QCM géré dans QCMFragment
        partie.setPhases(new ArrayList<>());
    }

    @Override
    public boolean verifierVictoire(PartieEnCours partie) {
        // Victoire si score >= 70% des questions
        return true; // géré dans QCMFragment
    }
}
