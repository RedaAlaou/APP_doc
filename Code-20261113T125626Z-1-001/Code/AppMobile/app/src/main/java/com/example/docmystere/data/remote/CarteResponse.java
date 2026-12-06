package com.example.docmystere.data.remote;

import com.google.gson.annotations.SerializedName;

/**
 * Modèle reçu depuis GET /api/cartes
 * Note : enseignantId est exclu côté serveur (ExclusionStrategy Gson).
 */
public class CarteResponse {

    @SerializedName("id")
    public int id;

    @SerializedName("specialiteId")
    public int specialiteId;

    @SerializedName("specialiteNom")
    public String specialiteNom;

    @SerializedName("nom")
    public String nom;

    @SerializedName("categorie")
    public String categorie;

    @SerializedName("appareil")
    public String appareil;

    @SerializedName("localisation")
    public String localisation;

    @SerializedName("fonction")
    public String fonction;

    @SerializedName("contexte")
    public String contexte;

    @SerializedName("definition")
    public String definition;

    @SerializedName("signesCliniques")
    public String signesCliniques;

    @SerializedName("pieges")
    public String pieges;

    @SerializedName("resume")
    public String resume;
}
