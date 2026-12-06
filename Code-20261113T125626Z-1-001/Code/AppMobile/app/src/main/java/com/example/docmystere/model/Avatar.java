package com.example.docmystere.model;

/**
 * Avatar médecin choisi par un joueur.
 * Correspond à AvatarEntity en base locale.
 */
public class Avatar {
    private int    id;
    private String nom;
    private String imageRes; // ex: "avatar_1" → R.drawable.avatar_1

    public Avatar(int id, String nom, String imageRes) {
        this.id       = id;
        this.nom      = nom;
        this.imageRes = imageRes;
    }

    public int    getId()       { return id; }
    public String getNom()      { return nom; }
    public String getImageRes() { return imageRes; }
}
