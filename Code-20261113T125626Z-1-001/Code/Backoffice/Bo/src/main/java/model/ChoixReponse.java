package model;

public class ChoixReponse {
    private int     id;
    private int     questionId;
    private String  texte;
    private boolean bonneReponse;

    public ChoixReponse() {}

    public int     getId()           { return id; }
    public int     getQuestionId()   { return questionId; }
    public String  getTexte()        { return texte; }
    public boolean isBonneReponse()  { return bonneReponse; }

    public void setId(int id)                       { this.id = id; }
    public void setQuestionId(int qId)              { this.questionId = qId; }
    public void setTexte(String texte)              { this.texte = texte; }
    public void setBonneReponse(boolean b)          { this.bonneReponse = b; }
}

