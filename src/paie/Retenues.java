package paie;

import java.io.Serializable;

/**
 * Classe gérant les retenues sur salaire (CNSS, IPR, etc.)
 * @author Gaelm
 */
public class Retenues implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private int id;
    private String matriculePersonnel;
    private double cnss;  // Caisse Nationale de Sécurité Sociale (8%)
    private double ipr;   // Impôt sur le Revenu des Personnes
    private double autres; // Autres retenues
    private String mois;
    private String annee;

    public Retenues() {
    }

    public Retenues(String matriculePersonnel, double cnss, double ipr, double autres, String mois, String annee) {
        this.matriculePersonnel = matriculePersonnel;
        this.cnss = cnss;
        this.ipr = ipr;
        this.autres = autres;
        this.mois = mois;
        this.annee = annee;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMatriculePersonnel() {
        return matriculePersonnel;
    }

    public void setMatriculePersonnel(String matriculePersonnel) {
        this.matriculePersonnel = matriculePersonnel;
    }

    public double getCnss() {
        return cnss;
    }

    public void setCnss(double cnss) {
        this.cnss = cnss;
    }

    public double getIpr() {
        return ipr;
    }

    public void setIpr(double ipr) {
        this.ipr = ipr;
    }

    public double getAutres() {
        return autres;
    }

    public void setAutres(double autres) {
        this.autres = autres;
    }

    public double getTotalRetenues() {
        return cnss + ipr + autres;
    }

    public String getMois() {
        return mois;
    }

    public void setMois(String mois) {
        this.mois = mois;
    }

    public String getAnnee() {
        return annee;
    }

    public void setAnnee(String annee) {
        this.annee = annee;
    }

    @Override
    public String toString() {
        return "Retenues{" +
                "CNSS=" + cnss +
                ", IPR=" + ipr +
                ", Autres=" + autres +
                '}';
    }
}
