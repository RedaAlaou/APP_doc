package com.example.docmystere.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.docmystere.data.local.entity.PartieHistoriqueEntity;

import java.util.List;

@Dao
public interface PartieHistoriqueDao {

    @Insert
    long insert(PartieHistoriqueEntity partie);

    /** Plus récentes en premier (écran Historique). */
    @Query("SELECT * FROM partie_historique ORDER BY dateDebut DESC")
    LiveData<List<PartieHistoriqueEntity>> getAll();

    /** Ordre chronologique (export CSV). */
    @Query("SELECT * FROM partie_historique ORDER BY dateDebut ASC")
    List<PartieHistoriqueEntity> getAllSync();
}
