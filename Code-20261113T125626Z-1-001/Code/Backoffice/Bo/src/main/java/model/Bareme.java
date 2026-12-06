package model;

public class Bareme {
    private int id;
    private int specialiteId;
    private int nbBonnesReponses;
    private double pointsBonneReponse;
    private double pointsMauvaiseReponse;
    private double pointsBonneNonCochee;

    public Bareme() {}

    public Bareme(int specialiteId, int nbBonnesReponses,
                  double pointsBonneReponse, double pointsMauvaiseReponse,
                  double pointsBonneNonCochee) {
        this.specialiteId = specialiteId;
        this.nbBonnesReponses = nbBonnesReponses;
        this.pointsBonneReponse = pointsBonneReponse;
        this.pointsMauvaiseReponse = pointsMauvaiseReponse;
        this.pointsBonneNonCochee = pointsBonneNonCochee;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSpecialiteId() { return specialiteId; }
    public void setSpecialiteId(int specialiteId) { this.specialiteId = specialiteId; }

    public int getNbBonnesReponses() { return nbBonnesReponses; }
    public void setNbBonnesReponses(int nbBonnesReponses) { this.nbBonnesReponses = nbBonnesReponses; }

    public double getPointsBonneReponse() { return pointsBonneReponse; }
    public void setPointsBonneReponse(double pointsBonneReponse) { this.pointsBonneReponse = pointsBonneReponse; }

    public double getPointsMauvaiseReponse() { return pointsMauvaiseReponse; }
    public void setPointsMauvaiseReponse(double pointsMauvaiseReponse) { this.pointsMauvaiseReponse = pointsMauvaiseReponse; }

    public double getPointsBonneNonCochee() { return pointsBonneNonCochee; }
    public void setPointsBonneNonCochee(double pointsBonneNonCochee) { this.pointsBonneNonCochee = pointsBonneNonCochee; }
}