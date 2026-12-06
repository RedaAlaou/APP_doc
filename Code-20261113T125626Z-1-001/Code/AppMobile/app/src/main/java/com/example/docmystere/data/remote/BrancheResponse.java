package com.example.docmystere.data.remote;

import com.google.gson.annotations.SerializedName;

/**
 * Modèle reçu depuis GET /api/branches
 * Gson mappe automatiquement le JSON vers ces champs.
 */
public class BrancheResponse {

    @SerializedName("id")
    public int id;

    @SerializedName("nom")
    public String nom;

    @SerializedName("icone")
    public String icone;
}
