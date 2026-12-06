package com.example.docmystere.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entité Room — Avatar médecin.
 * Données 100% locales — jamais synchronisées avec le serveur.
 * Les 12 avatars sont pré-chargés au premier lancement.
 * imageRes = nom de la ressource dans res/drawable/
 * ex: "avatar_1", "avatar_2", ..., "avatar_12"
 */
@Entity(tableName = "avatar")
public class AvatarEntity {

    @PrimaryKey
    public int    id;
    public String nom;
    public String imageRes;  // ex: "avatar_1" → R.drawable.avatar_1

    public AvatarEntity() {}

    public AvatarEntity(int id, String nom, String imageRes) {
        this.id       = id;
        this.nom      = nom;
        this.imageRes = imageRes;
    }
}
