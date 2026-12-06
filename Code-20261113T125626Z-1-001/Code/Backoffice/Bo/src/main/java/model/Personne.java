package model;

public class Personne {

    private int    id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String motDePasse;
    private String role;       // "admin" ou "enseignant"
    private String specialite;
    private String branche;

    public Personne() {}

    // ===== GETTERS =====
    public int    getId()         { return id; }
    public String getNom()        { return nom; }
    public String getPrenom()     { return prenom; }
    public String getEmail()      { return email; }
    public String getTelephone()  { return telephone; }
    public String getMotDePasse() { return motDePasse; }
    public String getRole()       { return role; }
    public String getSpecialite() { return specialite; }
    public String getBranche()    { return branche; }

    // ===== SETTERS =====
    public void setId(int id)                  { this.id = id; }
    public void setNom(String nom)             { this.nom = nom; }
    public void setPrenom(String prenom)       { this.prenom = prenom; }
    public void setEmail(String email)         { this.email = email; }
    public void setTelephone(String tel)       { this.telephone = tel; }
    public void setMotDePasse(String mdp)      { this.motDePasse = mdp; }
    public void setRole(String role)           { this.role = role; }
    public void setSpecialite(String s)        { this.specialite = s; }
    public void setBranche(String b)           { this.branche = b; }

    // Nom complet
    public String getNomComplet() { return prenom + " " + nom; }

    // Vérifie si c'est un admin
    public boolean isAdmin() { return "admin".equals(role); }
}
