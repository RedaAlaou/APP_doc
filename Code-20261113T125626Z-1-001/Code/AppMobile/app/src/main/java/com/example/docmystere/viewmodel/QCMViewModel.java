package com.example.docmystere.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.dao.BaremeDao;
import com.example.docmystere.data.local.dao.QuestionDao;
import com.example.docmystere.data.local.dao.SpecialiteDao;
import com.example.docmystere.data.local.entity.BaremeEntity;
import com.example.docmystere.data.local.entity.ChoixReponseEntity;
import com.example.docmystere.data.local.entity.QuestionEntity;
import com.example.docmystere.data.local.entity.SpecialiteEntity;
import com.example.docmystere.model.QuestionAvecChoix;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QCMViewModel extends AndroidViewModel {

    private final QuestionDao     questionDao;
    private final BaremeDao       baremeDao;
    private final SpecialiteDao   specialiteDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final List<QuestionAvecChoix> questions = new ArrayList<>();

    // ✅ Barème indexé par nbBonnesReponses → {pBonne, pMauvaise, pNonCochee}
    private final Map<Integer, BaremeEntity> baremeMap = new HashMap<>();

    private float scoreFinal  = 0f; // score brut accumulé
    private float scoreFinalMax = 20f; // score_final de la spécialité (défaut 20)
    private int   currentIndex = 0;
    private int   niveau;

    private final MutableLiveData<QuestionAvecChoix> questionCourante = new MutableLiveData<>();
    private final MutableLiveData<Float>             scoreFinale      = new MutableLiveData<>();
    private final MutableLiveData<Boolean>           aucuneQuestion   = new MutableLiveData<>(false);
    private volatile boolean charge = false;

    public QCMViewModel(Application app) {
        super(app);
        questionDao   = AppDatabase.getInstance(app).questionDao();
        baremeDao     = AppDatabase.getInstance(app).baremeDao();
        specialiteDao = AppDatabase.getInstance(app).specialiteDao();
    }

    public LiveData<QuestionAvecChoix> getQuestionCourante() { return questionCourante; }
    public LiveData<Float>             getScoreFinale()      { return scoreFinale; }
    public LiveData<Boolean>           getAucuneQuestion()   { return aucuneQuestion; }

    public int   getNiveau()       { return niveau; }
    public int   getTotal()        { return questions.size(); }
    public int   getIndexCourant() { return currentIndex; }
    public float getScore()        { return scoreFinal; }
    public float getScoreMax()     { return scoreFinalMax; }

    /**
     * Score normalisé sur scoreFinalMax (ex: 20).
     * Limité entre 0 et scoreFinalMax.
     */
    public float getScoreNormalise() {
        return Math.max(0f, Math.min(scoreFinal, scoreFinalMax));
    }

    public void charger(int specialiteId, int niv) {
        this.niveau   = niv;
        scoreFinal    = 0f;
        scoreFinalMax = 20f; // valeur par défaut, écrasée si la spécialité en définit une
        currentIndex  = 0;
        charge        = false;
        questions.clear();
        baremeMap.clear();
        scoreFinale.setValue(null);
        aucuneQuestion.setValue(false);

        executor.execute(() -> {
            // ✅ Charger le score_final de la spécialité
            SpecialiteEntity sp = specialiteDao.getById(specialiteId);
            if (sp != null && sp.scoreFinal > 0) scoreFinalMax = sp.scoreFinal;

            // ✅ Charger le barème de la spécialité dans une Map
            List<BaremeEntity> baremes = baremeDao.getBySpecialite(specialiteId);
            for (BaremeEntity b : baremes) {
                baremeMap.put(b.nbBonnesReponses, b);
            }

            // Charger les questions
            List<QuestionEntity> allQ = questionDao.getBySpecialiteId(specialiteId);
            List<QuestionAvecChoix> allQAC = new ArrayList<>();
            for (QuestionEntity q : allQ) {
                List<ChoixReponseEntity> choix = questionDao.getChoixByQuestion(q.id);
                Collections.shuffle(choix);
                allQAC.add(new QuestionAvecChoix(q, choix));
            }

            // Filtrage selon le niveau
            List<QuestionAvecChoix> filtered = new ArrayList<>();
            int targetCount;

            if (niveau == 1) {
                // Niveau 1 : questions à 1 bonne réponse uniquement
                for (QuestionAvecChoix qac : allQAC) {
                    if (qac.getNbBonnesReponses() == 1) filtered.add(qac);
                }
                targetCount = 10;
            } else if (niveau == 2) {
                // Niveau 2 : questions à ≥ 1 bonne réponse (mix)
                for (QuestionAvecChoix qac : allQAC) {
                    if (qac.getNbBonnesReponses() >= 1) filtered.add(qac);
                }
                targetCount = 10;
            } else {
                // Niveau 3 : toutes les questions (y compris 0 réponse) + chrono
                filtered.addAll(allQAC);
                targetCount = 15;
            }

            Collections.shuffle(filtered);
            int count = Math.min(targetCount, filtered.size());
            for (int i = 0; i < count; i++) questions.add(filtered.get(i));

            if (!questions.isEmpty()) {
                questionCourante.postValue(questions.get(0));
            } else {
                // Aucune question disponible → prévenir l'écran au lieu de rester bloqué
                aucuneQuestion.postValue(true);
            }
            charge = true;
        });
    }

    /** true quand le chargement est terminé (questions prêtes ou liste vide). */
    public boolean estCharge() { return charge; }

    /**
     * ✅ Calcul des points depuis le barème de la BDD.
     *
     * @param nbBonnesReponses  nombre de bonnes réponses dans la question
     * @param nbBonnesCliquees  nombre de bonnes réponses cochées par le joueur
     * @param nbMauvaisesCliquees nombre de mauvaises réponses cochées
     * @param modeZeroReponse   true si la question a 0 bonne réponse
     * @param aCliqueSurZero    true si le joueur a cliqué "Aucune réponse correcte"
     */
    public void ajouterScoreDepuisBareme(
            int nbBonnesReponses,
            int nbBonnesCliquees,
            int nbMauvaisesCliquees,
            boolean modeZeroReponse,
            boolean aCliqueSurZero) {

        if (modeZeroReponse) {
            // ✅ Question à 0 bonne réponse :
            // Joueur a cliqué "Aucune réponse" → +2 points fixes
            // Joueur a cliqué une réponse → 0
            if (aCliqueSurZero) scoreFinal += 2f;
            return;
        }

        BaremeEntity bareme = baremeMap.get(nbBonnesReponses);
        if (bareme == null) {
            // Pas de barème défini → règle par défaut : 2 pts si tout bon
            if (nbBonnesCliquees == nbBonnesReponses && nbMauvaisesCliquees == 0) {
                scoreFinal += 2f;
            }
            return;
        }

        float points = 0f;

        // +points pour chaque bonne réponse cochée
        points += nbBonnesCliquees * bareme.pointsBonneReponse;

        // -points pour chaque mauvaise réponse cochée
        points += nbMauvaisesCliquees * bareme.pointsMauvaiseReponse;

        // -points pour chaque bonne réponse non cochée
        int bonnesNonCochees = nbBonnesReponses - nbBonnesCliquees;
        points += bonnesNonCochees * bareme.pointsBonneNonCochee;

        scoreFinal += points;
    }

    public void suivant() {
        currentIndex++;
        if (currentIndex < questions.size()) {
            questionCourante.postValue(questions.get(currentIndex));
        } else {
            scoreFinale.postValue(scoreFinal);
        }
    }
}