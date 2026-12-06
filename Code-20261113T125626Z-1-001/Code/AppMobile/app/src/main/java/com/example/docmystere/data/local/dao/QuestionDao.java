package com.example.docmystere.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.docmystere.data.local.entity.ChoixReponseEntity;
import com.example.docmystere.data.local.entity.QuestionEntity;

import java.util.List;

@Dao
public interface QuestionDao {

    @Query("SELECT * FROM question WHERE carteId = :carteId")
    List<QuestionEntity> getByCarteId(int carteId);

    // ✅ Questions d'une spécialité (via carte)
    @Query("SELECT q.* FROM question q INNER JOIN carte c ON q.carteId = c.id WHERE c.specialiteId = :specialiteId")
    List<QuestionEntity> getBySpecialiteId(int specialiteId);

    // ✅ Compte pour vérification opérationnelle QCM (≥ 10)
    @Query("SELECT COUNT(*) FROM question q INNER JOIN carte c ON q.carteId = c.id WHERE c.specialiteId = :specialiteId")
    int countBySpecialite(int specialiteId);

    @Query("SELECT * FROM choix_reponse WHERE questionId = :questionId")
    List<ChoixReponseEntity> getChoixByQuestion(int questionId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertQuestions(List<QuestionEntity> questions);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertChoix(List<ChoixReponseEntity> choix);

    @Query("DELETE FROM question")
    void deleteAllQuestions();

    @Query("DELETE FROM choix_reponse")
    void deleteAllChoix();

    // ✅ Suppression par spécialité (sync)
    @Query("DELETE FROM choix_reponse WHERE questionId IN " +
            "(SELECT q.id FROM question q INNER JOIN carte c ON q.carteId = c.id WHERE c.specialiteId = :specialiteId)")
    void deleteChoixBySpecialite(int specialiteId);

    @Query("DELETE FROM question WHERE carteId IN " +
            "(SELECT id FROM carte WHERE specialiteId = :specialiteId)")
    void deleteBySpecialite(int specialiteId);

    /** Compte total de toutes les questions en base (toutes spécialités confondues) */
    @Query("SELECT COUNT(*) FROM question")
    int countAll();
}