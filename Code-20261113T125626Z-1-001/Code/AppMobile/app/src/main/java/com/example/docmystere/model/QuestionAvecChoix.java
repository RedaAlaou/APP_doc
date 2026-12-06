package com.example.docmystere.model;

import com.example.docmystere.data.local.entity.ChoixReponseEntity;
import com.example.docmystere.data.local.entity.QuestionEntity;

import java.util.ArrayList;
import java.util.List;

public class QuestionAvecChoix {

    public QuestionEntity           question;
    public List<ChoixReponseEntity> choix;

    public QuestionAvecChoix(QuestionEntity question, List<ChoixReponseEntity> choix) {
        this.question = question;
        this.choix    = new ArrayList<>(choix);
    }

    /** 0 à N bonnes réponses */
    public int getNbBonnesReponses() {
        int count = 0;
        for (ChoixReponseEntity c : choix) if (c.bonneReponse) count++;
        return count;
    }

    /** Vrai si la question a une image */
    public boolean hasImage() {
        return question.imagePath != null && !question.imagePath.trim().isEmpty();
    }

    public List<Integer> getBonnesReponsesIds() {
        List<Integer> ids = new ArrayList<>();
        for (ChoixReponseEntity c : choix) if (c.bonneReponse) ids.add(c.id);
        return ids;
    }
}