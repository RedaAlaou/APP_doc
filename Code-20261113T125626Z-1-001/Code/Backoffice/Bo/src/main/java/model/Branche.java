package model;

public class Branche {
    private int    id;
    private String nom;
    private String icone;

    public Branche() {}

    public int    getId()    { return id; }
    public String getNom()   { return nom; }
    public String getIcone() { return icone; }

    public void setId(int id)          { this.id = id; }
    public void setNom(String nom)     { this.nom = nom; }
    public void setIcone(String icone) { this.icone = icone; }
}
