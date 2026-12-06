package com.example.docmystere.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.docmystere.data.local.entity.CarteEntity;

import java.util.List;

/**
 * DAO Room pour les cartes médicales.
 * Opérations CRUD + requêtes de vérification.
 */
@Dao
public interface CarteDao {

    // Cartes d'une spécialité (LiveData)
    @Query("SELECT * FROM carte WHERE specialiteId = :specialiteId ORDER BY nom")
    LiveData<List<CarteEntity>> getBySpecialite(int specialiteId);

    // Toutes les cartes
    @Query("SELECT * FROM carte ORDER BY nom")
    LiveData<List<CarteEntity>> getAll();

    // Une carte par id (pour la phase de jeu)
    @Query("SELECT * FROM carte WHERE id = :id")
    CarteEntity getById(int id);

    // Sync depuis API
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<CarteEntity> cartes);

    @Query("DELETE FROM carte")
    void deleteAll();

    // Vérifier si la table est vide
    @Query("SELECT COUNT(*) FROM carte")
    int count();

    // Vérifier si une spécialité a au moins une carte
    @Query("SELECT COUNT(*) FROM carte WHERE specialiteId = :specialiteId")
    int countBySpecialite(int specialiteId);

    // Requête synchrone pour charger les cartes d'une spécialité
    @Query("SELECT * FROM carte WHERE specialiteId = :specialiteId ORDER BY nom")
    List<CarteEntity> getBySpecialiteSync(int specialiteId);


    @Query("SELECT COUNT(*) FROM carte")
    int countAll();
}