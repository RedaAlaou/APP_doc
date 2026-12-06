package com.example.docmystere.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;


import com.example.docmystere.data.local.entity.BrancheEntity;

import java.util.List;

@Dao
public interface BrancheDao {

    // Lire toutes les branches (LiveData → mise à jour auto de l'UI)
    @Query("SELECT * FROM branche ORDER BY nom")
    LiveData<List<BrancheEntity>> getAll();

    // Insérer ou remplacer (sync depuis API)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<BrancheEntity> branches);

    // Vider la table avant resync
    @Query("DELETE FROM branche")
    void deleteAll();

}
