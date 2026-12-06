package com.example.docmystere.data.remote;

import com.google.gson.annotations.SerializedName;

/**
 * Modèle reçu depuis GET /api/specialites
 */
public class SpecialiteResponse {

    @SerializedName("id")
    public int id;

    @SerializedName("nom")
    public String nom;

    @SerializedName("icone")
    public String icone;

    @SerializedName("description")
    public String description;

    @SerializedName("brancheId")
    public int brancheId;

    @SerializedName("brancheNom")
    public String brancheNom;

    @SerializedName("scoreFinal")
    public float scoreFinal; // ✅ score maximum de la spécialité (ex: 20.0)
}