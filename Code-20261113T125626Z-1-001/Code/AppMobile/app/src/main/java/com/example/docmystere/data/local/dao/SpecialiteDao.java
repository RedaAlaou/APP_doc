package com.example.docmystere.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.docmystere.data.local.entity.SpecialiteEntity;

import java.util.List;

@Dao
public interface SpecialiteDao {

    // Toutes les spécialités d'une branche
    @Query("SELECT * FROM specialite WHERE brancheId = :brancheId ORDER BY nom")
    LiveData<List<SpecialiteEntity>> getByBranche(int brancheId);

    // Toutes les spécialités (LiveData — observée par les fragments)
    @Query("SELECT * FROM specialite ORDER BY nom")
    LiveData<List<SpecialiteEntity>> getAll();

    // Toutes les spécialités (synchrone — pour la sync du barème au démarrage)
    @Query("SELECT * FROM specialite")
    List<SpecialiteEntity> getAllSync();

    // Une spécialité par ID (synchrone — pour charger scoreFinal dans QCMViewModel)
    @Query("SELECT * FROM specialite WHERE id = :id LIMIT 1")
    SpecialiteEntity getById(int id); // ✅ ajouté

    // Sync depuis API
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<SpecialiteEntity> specialites);

    @Query("DELETE FROM specialite")
    void deleteAll();

    @Query("DELETE FROM specialite WHERE brancheId = :brancheId")
    void deleteByBranche(int brancheId);
}