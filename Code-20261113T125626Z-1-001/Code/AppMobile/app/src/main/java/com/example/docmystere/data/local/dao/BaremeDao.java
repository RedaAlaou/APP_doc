package com.example.docmystere.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.docmystere.data.local.entity.BaremeEntity;
import java.util.List;

@Dao
public interface BaremeDao {

    @Query("SELECT * FROM bareme WHERE specialiteId = :specialiteId")
    List<BaremeEntity> getBySpecialite(int specialiteId);

    @Query("SELECT * FROM bareme WHERE specialiteId = :specialiteId AND nbBonnesReponses = :nb LIMIT 1")
    BaremeEntity getBySpecialiteEtNb(int specialiteId, int nb);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<BaremeEntity> baremes);

    @Query("DELETE FROM bareme WHERE specialiteId = :specialiteId")
    void deleteBySpecialite(int specialiteId);

    @Query("DELETE FROM bareme")
    void deleteAll();
}