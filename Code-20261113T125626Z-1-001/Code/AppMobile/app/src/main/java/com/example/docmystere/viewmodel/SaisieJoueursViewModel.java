package com.example.docmystere.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;


import com.example.docmystere.data.local.entity.AvatarEntity;
import com.example.docmystere.data.repository.AvatarRepository;
import com.example.docmystere.model.Avatar;
import com.example.docmystere.model.Joueur;
import com.example.docmystere.model.PartieEnCours;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel de la saisie des joueurs.
 * Gère la liste des joueurs ajoutés et les avatars disponibles.
 */
public class SaisieJoueursViewModel extends AndroidViewModel {

    private final AvatarRepository avatarRepository;

    // Avatars disponibles (depuis Room)
    public final LiveData<List<AvatarEntity>> avatars;

    // Joueurs ajoutés
    private final MutableLiveData<List<Joueur>> _joueurs = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<Joueur>> joueurs = _joueurs;

    // Erreur de validation
    private final MutableLiveData<String> _erreur = new MutableLiveData<>();
    public final LiveData<String> erreur = _erreur;

    // Partie prête à démarrer
    private final MutableLiveData<Boolean> _partiePrete = new MutableLiveData<>(false);
    public final LiveData<Boolean> partiePrete = _partiePrete;

    public SaisieJoueursViewModel(Application application) {
        super(application);
        avatarRepository = new AvatarRepository(application);
        avatars = avatarRepository.getAll();
    }

    // Ajouter un joueur
    public void ajouterJoueur(String nom, AvatarEntity avatarEntity) {
        if (nom == null || nom.trim().isEmpty()) {
            _erreur.setValue("Entrez un nom.");
            return;
        }

        // Vérifier si le nom est déjà pris
        List<Joueur> liste = _joueurs.getValue();
        if (liste != null) {
            for (Joueur j : liste) {
                if (j.getNom().equalsIgnoreCase(nom.trim())) {
                    _erreur.setValue("Ce nom est déjà utilisé.");
                    return;
                }
            }
        }

        // Créer l'avatar et le joueur
        Avatar avatar = new Avatar(
                avatarEntity.id,
                avatarEntity.nom,
                avatarEntity.imageRes
        );
        Joueur joueur = new Joueur(nom.trim(), avatar);

        List<Joueur> nouvelle = new ArrayList<>();
        if (liste != null) nouvelle.addAll(liste);
        nouvelle.add(joueur);
        _joueurs.setValue(nouvelle);
        _erreur.setValue(null);
    }

    // Pré-remplir avec les joueurs de la session (nouvelle manche) — une seule fois
    private boolean prerempli = false;
    public void preremplir(List<Joueur> liste) {
        if (prerempli) return;
        prerempli = true;
        List<Joueur> actuels = _joueurs.getValue();
        if (actuels == null || actuels.isEmpty()) _joueurs.setValue(new ArrayList<>(liste));
    }

    // Vider la liste (nouvelle session / nouveau groupe)
    public void viderJoueurs() {
        _joueurs.setValue(new ArrayList<>());
    }

    // Supprimer un joueur
    public void supprimerJoueur(int index) {
        List<Joueur> liste = new ArrayList<>(_joueurs.getValue());
        liste.remove(index);
        _joueurs.setValue(liste);
    }

    // Valider et lancer la partie
    public void validerEtLancer() {
        List<Joueur> liste = _joueurs.getValue();
        if (liste == null || liste.size() < 3) {
            _erreur.setValue("Minimum 3 joueurs requis.");
            return;
        }

        // Vérifier la règle du mode choisi
        PartieEnCours partie = PartieEnCours.getInstance();
        if (partie.getModeJeu() != null &&
                !partie.getModeJeu().getRegleJeu().validerNbJoueurs(liste.size())) {
            int min = partie.getModeJeu().getRegleJeu().getMinJoueurs();
            int max = partie.getModeJeu().getRegleJeu().getMaxJoueurs();
            _erreur.setValue("Ce mode nécessite entre " + min + " et " + max + " joueurs.");
            return;
        }

        // Tout est bon → stocker les joueurs
        partie.setJoueurs(liste);
        // Mémoriser le groupe : il sera proposé à la prochaine manche
        com.example.docmystere.model.Session.get(getApplication()).definirJoueurs(liste);
        _partiePrete.setValue(true);
    }

    public int getNbJoueurs() {
        List<Joueur> liste = _joueurs.getValue();
        return liste != null ? liste.size() : 0;
    }
}
