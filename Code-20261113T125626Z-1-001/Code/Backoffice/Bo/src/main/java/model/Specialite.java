package model;

public class Specialite {
    private int    id;
    private String nom;
    private String icone;
    private String description;
    private int    brancheId;
    private String brancheNom;
    private double scoreFinal;  // score sur lequel la note QCM sera calculée

    public Specialite() {}

    public int    getId()           { return id; }
    public String getNom()          { return nom; }
    public String getIcone()        { return icone; }
    public String getDescription()  { return description; }
    public int    getBrancheId()    { return brancheId; }
    public String getBrancheNom()   { return brancheNom; }
    public double getScoreFinal()   { return scoreFinal; }

    public void setId(int id)                     { this.id = id; }
    public void setNom(String nom)                { this.nom = nom; }
    public void setIcone(String icone)            { this.icone = icone; }
    public void setDescription(String d)          { this.description = d; }
    public void setBrancheId(int brancheId)       { this.brancheId = brancheId; }
    public void setBrancheNom(String brancheNom)  { this.brancheNom = brancheNom; }
    public void setScoreFinal(double scoreFinal)  { this.scoreFinal = scoreFinal; }
}