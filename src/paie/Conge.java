package paie;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Classe représentant les congés du personnel
 * @author Gaelm
 */
public class Conge implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private int id;
    private String matriculePersonnel;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String type; // Congé payé, congé maladie, congé sans solde, etc.
    private String motif;
    private String statut; // En attente, Approuvé, Rejeté
    private double impactSalaire;

    public Conge() {
    }

    public Conge(String matriculePersonnel, LocalDate dateDebut, LocalDate dateFin, 
                 String type, String motif) {
        this.matriculePersonnel = matriculePersonnel;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.type = type;
        this.motif = motif;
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

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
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

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public double getImpactSalaire() {
        return impactSalaire;
    }

    public void setImpactSalaire(double impactSalaire) {
        this.impactSalaire = impactSalaire;
    }

    public long getNombreJours() {
        return ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;
    }

    @Override
    public String toString() {
        return type + " (" + getNombreJours() + " jours) - " + motif;
    }
}
