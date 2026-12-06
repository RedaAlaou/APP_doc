package com.example.docmystere.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.docmystere.data.local.entity.DifferentielEntity;

import java.util.List;

@Dao
public interface DifferentielDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<DifferentielEntity> differentiels);

    @Query("DELETE FROM differentiel")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM differentiel WHERE carteId IN " +
            "(SELECT id FROM carte WHERE specialiteId = :specialiteId)")
    int countBySpecialite(int specialiteId);

    @Query("SELECT * FROM differentiel WHERE carteId = :carteId")
    List<DifferentielEntity> getByCarteId(int carteId);
}