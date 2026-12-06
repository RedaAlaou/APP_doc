package com.example.docmystere.model;


import com.example.docmystere.data.local.entity.CarteEntity;

import java.util.List;

/**
 * Carte pathologie utilisée pendant le jeu.
 * Construite à partir de CarteEntity (Room).
 * Contient aussi les différentiels pour la correction pédagogique.
 */
public class CartePathologie {

    private int    id;
    private String nom;
    private String categorie;
    private String appareil;
    private String localisation;
    private String fonction;
    private String contexte;
    private String definition;
    private String signesCliniques;
    private String pieges;
    private String resume;
    private String specialiteNom;
    private List<CartePathologie> differentiels;

    // Constructeur depuis CarteEntity (Room)
    public static CartePathologie fromEntity(CarteEntity e) {
        CartePathologie c = new CartePathologie();
        c.id              = e.id;
        c.nom             = e.nom;
        c.categorie       = e.categorie;
        c.appareil        = e.appareil;
        c.localisation    = e.localisation;
        c.fonction        = e.fonction;
        c.contexte        = e.contexte;
        c.definition      = e.definition;
        c.signesCliniques = e.signesCliniques;
        c.pieges          = e.pieges;
        c.resume          = e.resume;
        c.specialiteNom   = e.specialiteNom;
        return c;
    }

    // ===== GETTERS =====
    public int    getId()              { return id; }
    public String getNom()             { return nom; }
    public String getCategorie()       { return categorie; }
    public String getAppareil()        { return appareil; }
    public String getLocalisation()    { return localisation; }
    public String getFonction()        { return fonction; }
    public String getContexte()        { return contexte; }
    public String getDefinition()      { return definition; }
    public String getSignesCliniques() { return signesCliniques; }
    public String getPieges()          { return pieges; }
    public String getResume()          { return resume; }
    public String getSpecialiteNom()   { return specialiteNom; }
    public List<CartePathologie> getDifferentiels() { return differentiels; }

    public void setDifferentiels(List<CartePathologie> d) { this.differentiels = d; }
}
