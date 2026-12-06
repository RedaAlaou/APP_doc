package com.example.docmystere.model;

/**
 * Rôle attribué à un joueur en début de partie.
 * aCarte = true  → le joueur a accès à la carte pathologie (Médecin)
 * aCarte = false → le joueur n'a pas la carte (Doc Mystère)
 */
public class Role {

    // Noms des rôles
    public static final String MEDECIN      = "Médecin";
    public static final String DOC_MYSTERE  = "Doc Mystère";
    public static final String MAUVAIS_DOC  = "Mauvais Docteur";

    private int     id;
    private String  nom;
    private boolean aCarte;   // accès à la vraie carte pathologie
    private int     nombre;   // combien de joueurs ont ce rôle

    public Role(int id, String nom, boolean aCarte, int nombre) {
        this.id     = id;
        this.nom    = nom;
        this.aCarte = aCarte;
        this.nombre = nombre;
    }

    public int     getId()     { return id; }
    public String  getNom()    { return nom; }
    public boolean isACarte()  { return aCarte; }
    public int     getNombre() { return nombre; }

    public boolean isDocMystere()  { return DOC_MYSTERE.equals(nom); }
    public boolean isMauvaisDoc()  { return MAUVAIS_DOC.equals(nom); }
    public boolean isMedecin()     { return MEDECIN.equals(nom); }
}
