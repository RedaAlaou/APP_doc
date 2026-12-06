package model;

public class CarteMedicale {

    private int    id;
    private int    enseignantId;
    private int    specialiteId;
    private String specialiteNom;
    private String nom;
    private String categorie;
    private String appareil;
    private String localisation;
    private String fonction;
    private String contexte;
    private String definition;
    private String signesCliniques;
    private String pieges;
    private String resume;

    public CarteMedicale() {}

    // GETTERS
    public int    getId()              { return id; }
    public int    getEnseignantId()    { return enseignantId; }
    public int    getSpecialiteId()    { return specialiteId; }
    public String getSpecialiteNom()   { return specialiteNom; }
    public String getNom()             { return nom; }
    public String getCategorie()       { return categorie; }
    public String getAppareil()        { return appareil; }
    public String getLocalisation()    { return localisation; }
    public String getFonction()        { return fonction; }
    public String getContexte()        { return contexte; }
    public String getDefinition()      { return definition; }
    public String getSignesCliniques() { return signesCliniques; }
    public String getPieges()          { return pieges; }
    public String getResume()          { return resume; }

    // SETTERS
    public void setId(int id)                    { this.id = id; }
    public void setEnseignantId(int eid)         { this.enseignantId = eid; }
    public void setSpecialiteId(int sid)         { this.specialiteId = sid; }
    public void setSpecialiteNom(String snom)    { this.specialiteNom = snom; }
    public void setNom(String nom)               { this.nom = nom; }
    public void setCategorie(String categorie)   { this.categorie = categorie; }
    public void setAppareil(String appareil)     { this.appareil = appareil; }
    public void setLocalisation(String l)        { this.localisation = l; }
    public void setFonction(String f)            { this.fonction = f; }
    public void setContexte(String c)            { this.contexte = c; }
    public void setDefinition(String d)          { this.definition = d; }
    public void setSignesCliniques(String s)     { this.signesCliniques = s; }
    public void setPieges(String p)              { this.pieges = p; }
    public void setResume(String r)              { this.resume = r; }
}