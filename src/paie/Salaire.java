package paie;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Classe représentant le salaire et le bulletin de paie
 *
 * @author Gaelm
 */
public class Salaire implements Serializable {

    private static final long serialVersionUID = 1L;
    private int id;
    private String matriculePersonnel;
    private String mois;
    private String annee;
    private double salaireMensuel;
    private double primes;
    private double gratification;
    private double cnss;
    private double ipr;
    private double autresRetenues;
    private LocalDate dateCalcul;

    public Salaire() {
    }

    public Salaire(String matriculePersonnel, String mois, String annee, double salaireMensuel) {
        this.matriculePersonnel = matriculePersonnel;
        this.mois = mois;
        this.annee = annee;
        this.salaireMensuel = salaireMensuel;
        this.dateCalcul = LocalDate.now();
    }

    // Getters et Setters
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

    public double getSalaireMensuel() {
        return salaireMensuel;
    }

    public void setSalaireMensuel(double salaireMensuel) {
        this.salaireMensuel = salaireMensuel;
    }

    public double getPrimes() {
        return primes;
    }

    public void setPrimes(double primes) {
        this.primes = primes;
    }

    public double getGratification() {
        return gratification;
    }

    public void setGratification(double gratification) {
        this.gratification = gratification;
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

    public double getAutresRetenues() {
        return autresRetenues;
    }

    public void setAutresRetenues(double autresRetenues) {
        this.autresRetenues = autresRetenues;
    }

    public LocalDate getDateCalcul() {
        return dateCalcul;
    }

    public void setDateCalcul(LocalDate dateCalcul) {
        this.dateCalcul = dateCalcul;
    }

    // Méthodes de calcul
    public double getSalaireBrut() {
        return salaireMensuel + primes + gratification;
    }

    public double getTotalRetenues() {
        return cnss + ipr + autresRetenues;
    }

    public double getSalaireNet() {
        return getSalaireBrut() - getTotalRetenues();
    }

    public void calculerRetenues() {
        // CNSS: 8% du salaire brut
        this.cnss = getSalaireBrut() * 0.08;

        // IPR: Progressif selon le salaire net
        double salaireNetAvantIPR = getSalaireBrut() - cnss;
        if (salaireNetAvantIPR <= 25000) {
            this.ipr = 0;
        } else if (salaireNetAvantIPR <= 50000) {
            this.ipr = (salaireNetAvantIPR - 25000) * 0.10;
        } else if (salaireNetAvantIPR <= 100000) {
            this.ipr = (25000 * 0.10) + ((salaireNetAvantIPR - 50000) * 0.20);
        } else {
            this.ipr = (25000 * 0.10) + (50000 * 0.20) + ((salaireNetAvantIPR - 100000) * 0.30);
        }
    }

    @Override
    public String toString() {
        return "Salaire{"
                + "mois='" + mois + '\''
                + ", annee='" + annee + '\''
                + ", salaireBrut=" + getSalaireBrut()
                + ", salaireNet=" + getSalaireNet()
                + '}';
    }
}

                 
                 
                 
                 
                 