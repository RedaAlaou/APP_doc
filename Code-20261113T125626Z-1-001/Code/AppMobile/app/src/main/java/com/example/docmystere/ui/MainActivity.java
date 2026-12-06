package com.example.docmystere.ui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.docmystere.R;
import com.example.docmystere.ui.accueil.AccueilFragment;
import com.example.docmystere.ui.accueil.SplashFragment;


/**
 * Unique Activity — Single-Activity Architecture.
 * Contient un seul conteneur (R.id.fragment_container).
 * Toute la navigation se fait via replaceFragment().
 * Style : navigation manuelle comme SuperQuiz (pas de Navigation Component).
 */
public class MainActivity extends AppCompatActivity {

    /**
     * Variable statique : remise à false si Android a tué le processus
     * (app en arrière-plan trop longtemps). Sert à détecter que l'état
     * de la partie (singleton PartieEnCours) a été perdu.
     */
    private static boolean processusActif = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Avant tout appel réseau : active les données embarquées dans l'APK
        com.example.docmystere.data.remote.RetrofitClient.init(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (savedInstanceState == null) {
            // Démarrage normal → Splash
            replaceFragment(new SplashFragment(), false);
        } else if (!processusActif) {
            // Le processus a été tué puis recréé : la partie en mémoire est perdue.
            // On repart de l'accueil au lieu de restaurer un écran de jeu vide (crash).
            com.example.docmystere.model.PartieEnCours.getInstance().reset();
            getSupportFragmentManager().popBackStack(
                    null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
            replaceFragment(new AccueilFragment(), false);
        }
        processusActif = true;
    }

    /**
     * Remplacer le fragment courant.
     * @param fragment     Le nouveau fragment à afficher
     * @param addToBackStack  true = on peut revenir en arrière
     */
    public void replaceFragment(Fragment fragment, boolean addToBackStack) {
        FragmentTransaction transaction = getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment);

        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        transaction.commit();
    }

    /**
     * Vide toute la pile, revient à l'accueil, puis ouvre éventuellement
     * un écran par-dessus (le retour arrière ramène alors à l'accueil).
     */
    public void retourAccueilPuis(@androidx.annotation.Nullable Fragment suivant) {
        getSupportFragmentManager().popBackStackImmediate(
                null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        replaceFragment(new AccueilFragment(), false);
        if (suivant != null) replaceFragment(suivant, true);
    }

    /**
     * Accès depuis les Fragments pour naviguer.
     * Utilisation : ((MainActivity) requireActivity()).replaceFragment(...)
     */
    public static MainActivity get(androidx.fragment.app.Fragment fragment) {
        return (MainActivity) fragment.requireActivity();
    }

    @Override
    public void onBackPressed() {
        // Gérer le retour arrière
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            super.onBackPressed();
        }
    }
}
