package model;

import java.util.List;

public class QuestionQCM {
    private int                id;
    private int                carteId;
    private String             enonce;
    private String             imagePath;
    private List<ChoixReponse> choix;

    public QuestionQCM() {}

    public int                 getId()        { return id; }
    public int                 getCarteId()   { return carteId; }
    public String              getEnonce()    { return enonce; }
    public String              getImagePath() { return imagePath; }
    public List<ChoixReponse>  getChoix()     { return choix; }

    public void setId(int id)                          { this.id = id; }
    public void setCarteId(int carteId)                { this.carteId = carteId; }
    public void setEnonce(String enonce)               { this.enonce = enonce; }
    public void setImagePath(String imagePath)         { this.imagePath = imagePath; }
    public void setChoix(List<ChoixReponse> choix)     { this.choix = choix; }
}