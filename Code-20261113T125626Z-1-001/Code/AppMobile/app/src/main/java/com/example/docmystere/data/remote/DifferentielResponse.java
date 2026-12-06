package com.example.docmystere.data.remote;

/**
 * Modèle de réponse API pour un lien différentiel.
 * Correspond à un enregistrement de la table carte_differentiel.
 *
 * Exemple JSON : {"carteId": 2, "differentielId": 1}
 */
public class DifferentielResponse {

    /** ID de la carte principale */
    public int carteId;

    /** ID de la carte utilisée comme différentiel */
    public int differentielId;
}