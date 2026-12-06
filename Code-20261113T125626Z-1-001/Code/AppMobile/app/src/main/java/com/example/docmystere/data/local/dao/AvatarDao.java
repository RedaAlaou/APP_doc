package com.example.docmystere.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;


import com.example.docmystere.data.local.entity.AvatarEntity;

import java.util.List;

@Dao
public interface AvatarDao {

    // Tous les avatars disponibles
    @Query("SELECT * FROM avatar ORDER BY id")
    LiveData<List<AvatarEntity>> getAll();

    // Version synchrone pour le init
    @Query("SELECT * FROM avatar ORDER BY id")
    List<AvatarEntity> getAllSync();

    // Un avatar par id
    @Query("SELECT * FROM avatar WHERE id = :id")
    AvatarEntity getById(int id);

    // Pré-charger les 12 avatars au premier lancement
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAll(List<AvatarEntity> avatars);

    // Vérifier si déjà initialisé
    @Query("SELECT COUNT(*) FROM avatar")
    int count();

    @Query("DELETE FROM avatar")
    void deleteAll();
}
