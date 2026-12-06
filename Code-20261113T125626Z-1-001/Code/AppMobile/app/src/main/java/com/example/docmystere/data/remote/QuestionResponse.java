package com.example.docmystere.data.remote;

import java.util.List;

/**
 * Réponse API — Question QCM.
 * Désérialisée depuis GET /api/questions?specialiteId=X
 * Contient la question, ses choix de réponses et l'image optionnelle.
 */
public class QuestionResponse {

    public int    id;
    public int    carteId;
    public String enonce;
    public String imagePath; // ✅ nom du fichier JPEG (null si pas d'image)
    public List<ChoixReponseResponse> choix;
}