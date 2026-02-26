package paie;

import java.io.Serializable;
import java.util.Objects;

/**
 * Classe représentant un membre du personnel
 *
 * @author Gaelm
 */
public class Personnel implements Serializable {

    private static final long serialVersionUID = 1L;
    private String matricule;
    private String nom;
    private String postnom;
    private String prenom;
    private String fonction;
    private String telephone;
    private String mail;
    private double salaireMensuel;
    private String dateEmbauche;
    private String statut;

    public Personnel(String matricule, String nom, String postnom, String prenom, String fonction,
            String telephone, String mail, double salaireMensuel, String dateEmbauche) {
        this.matricule = matricule;
        this.nom = nom;
        this.postnom = postnom;
        this.prenom = prenom;
        this.fonction = fonction;
        this.telephone = telephone;
        this.mail = mail;
        this.salaireMensuel = salaireMensuel;
        this.dateEmbauche = dateEmbauche;
        this.statut = "Actif";
    }

    public Personnel() {
        this.statut = "Actif";
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPostnom() {
        return postnom;
    }

    public void setPostnom(String postnom) {
        this.postnom = postnom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public double getSalaireMensuel() {
        return salaireMensuel;
    }

    public void setSalaireMensuel(double salaireMensuel) {
        this.salaireMensuel = salaireMensuel;
    }

    public String getDateEmbauche() {
        return dateEmbauche;
    }

    public void setDateEmbauche(String dateEmbauche) {
        this.dateEmbauche = dateEmbauche;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getNomComplet() {
        return nom + " " + postnom + " " + prenom;
    }

    @Override
    public String toString() {
        return getNomComplet() + " (" + matricule + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Personnel personnel = (Personnel) o;
        return Objects.equals(matricule, personnel.matricule);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricule);
    }
}
