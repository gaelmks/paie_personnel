package paie;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Classe représentant les primes accordées au personnel
 *
 * @author Gaelm
 */
public class Prime implements Serializable {

    private static final long serialVersionUID = 1L;
    private int id;
    private String matriculePersonnel;
    private double montant;
    private String type; // Prime de production, prime de rendement, prime annuelle, etc.
    private String motif;
    private LocalDate dateAttribution;
    private String statut; // En attente, Approuvée, Versée

    public Prime() {
    }

    public Prime(String matriculePersonnel, double montant, String type, String motif) {
        this.matriculePersonnel = matriculePersonnel;
        this.montant = montant;
        this.type = type;
        this.motif = motif;
        this.dateAttribution = LocalDate.now();
        this.statut = "En attente";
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

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public LocalDate getDateAttribution() {
        return dateAttribution;
    }

    public void setDateAttribution(LocalDate dateAttribution) {
        this.dateAttribution = dateAttribution;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    @Override
    public String toString() {
        return type + " - " + montant + " FC (" + motif + ")";
    }
}
