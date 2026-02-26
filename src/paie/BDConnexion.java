package paie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.Connection;

/**
 * Classe gérant la connexion et les opérations avec la base de données
 *
 * @author Gaelm
 */
public class BDConnexion {

    private Connection con = null;
    private Statement st;
    private ResultSet rs;

    /**
     * Constructeur - établit la connexion à la base de données
     */
    public BDConnexion() {
        connect();
    }

    public Connection connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/paie", "root", "");
            System.out.println("Connexion réussie");
        } catch (Exception e) {
            System.out.println("Erreur de connexion: " + e.getMessage());
        }
        return con;
    }

    /**
     * Vérifie si la connexion à la base de données est active
     */
    public boolean isConnected() {
        try {
            return con != null && !con.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Déconnecte la base de données
     */
    public void disconnect() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
                System.out.println("Déconnexion réussie");
            }
        } catch (SQLException e) {
            System.out.println("Erreur de déconnexion: " + e.getMessage());
        }
    }

    public void Maj(String requete) {
        try {
            if (con == null || con.isClosed()) {
                connect();
            }
            st = con.createStatement();
            st.executeUpdate(requete);
            System.out.println("Donnees enregistrees ");
        } catch (Exception e) {
            System.out.println("Echec de mise a jour" + e);
        }
    }

    // Opérations CRUD pour Personnel
    public void ajouterPersonnel(Personnel personnel) throws SQLException {
        if (con == null || con.isClosed()) {
            connect();
        }
        String requete = "INSERT INTO personnel (matricule, nom, postnom, prenom, fonction, telephone, mail, salaire_mensuel, date_embauche, statut) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = con.prepareStatement(requete)) {
            pstmt.setString(1, personnel.getMatricule());
            pstmt.setString(2, personnel.getNom());
            pstmt.setString(3, personnel.getPostnom());
            pstmt.setString(4, personnel.getPrenom());
            pstmt.setString(5, personnel.getFonction());
            pstmt.setString(6, personnel.getTelephone());
            pstmt.setString(7, personnel.getMail());
            pstmt.setDouble(8, personnel.getSalaireMensuel());
            pstmt.setString(9, personnel.getDateEmbauche());
            pstmt.setString(10, personnel.getStatut());
            pstmt.executeUpdate();
        }
    }

    public List<Personnel> getListePersonnel() throws SQLException {
        if (con == null || con.isClosed()) {
            connect();
        }
        List<Personnel> list = new ArrayList<>();
        String requete = "SELECT * FROM personnel WHERE statut = 'Actif'";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(requete)) {
            while (rs.next()) {
                Personnel p = new Personnel(
                        rs.getString("matricule"),
                        rs.getString("nom"),
                        rs.getString("postnom"),
                        rs.getString("prenom"),
                        rs.getString("fonction"),
                        rs.getString("telephone"),
                        rs.getString("mail"),
                        rs.getDouble("salaire_mensuel"),
                        rs.getString("date_embauche")
                );
                list.add(p);
            }
        }
        return list;
    }

    public Personnel getPersonnel(String matricule) throws SQLException {
        if (con == null || con.isClosed()) {
            connect();
        }
        String requete = "SELECT * FROM personnel WHERE matricule = ?";
        try (PreparedStatement pstmt = con.prepareStatement(requete)) {
            pstmt.setString(1, matricule);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Personnel(
                            rs.getString("matricule"),
                            rs.getString("nom"),
                            rs.getString("postnom"),
                            rs.getString("prenom"),
                            rs.getString("fonction"),
                            rs.getString("telephone"),
                            rs.getString("mail"),
                            rs.getDouble("salaire_mensuel"),
                            rs.getString("date_embauche")
                    );
                }
            }
        }
        return null;
    }

    public void mettreAJourPersonnel(Personnel personnel) throws SQLException {
        if (con == null || con.isClosed()) {
            connect();
        }
        String requete = "UPDATE personnel SET nom=?, postnom=?, prenom=?, fonction=?, telephone=?, mail=?, salaire_mensuel=? WHERE matricule=?";
        try (PreparedStatement pstmt = con.prepareStatement(requete)) {
            pstmt.setString(1, personnel.getNom());
            pstmt.setString(2, personnel.getPostnom());
            pstmt.setString(3, personnel.getPrenom());
            pstmt.setString(4, personnel.getFonction());
            pstmt.setString(5, personnel.getTelephone());
            pstmt.setString(6, personnel.getMail());
            pstmt.setDouble(7, personnel.getSalaireMensuel());
            pstmt.setString(8, personnel.getMatricule());
            pstmt.executeUpdate();
        }
    }

    public void supprimerPersonnel(String matricule) throws SQLException {
        if (con == null || con.isClosed()) {
            connect();
        }
        String requete = "UPDATE personnel SET statut='Inactif' WHERE matricule=?";
        try (PreparedStatement pstmt = con.prepareStatement(requete)) {
            pstmt.setString(1, matricule);
            pstmt.executeUpdate();
        }
    }

    // Opérations pour Salaire
    public void enregistrerSalaire(Salaire salaire) throws SQLException {
        if (con == null || con.isClosed()) {
            connect();
        }
        String requete = "INSERT INTO salaire (matricule, mois, annee, salaire_mensuel, primes, gratification, cnss, ipr, autres_retenues, date_calcul) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = con.prepareStatement(requete)) {
            pstmt.setString(1, salaire.getMatriculePersonnel());
            pstmt.setString(2, salaire.getMois());
            pstmt.setString(3, salaire.getAnnee());
            pstmt.setDouble(4, salaire.getSalaireMensuel());
            pstmt.setDouble(5, salaire.getPrimes());
            pstmt.setDouble(6, salaire.getGratification());
            pstmt.setDouble(7, salaire.getCnss());
            pstmt.setDouble(8, salaire.getIpr());
            pstmt.setDouble(9, salaire.getAutresRetenues());
            pstmt.setDate(10, java.sql.Date.valueOf(salaire.getDateCalcul()));
            pstmt.executeUpdate();
        }
    }

    public Salaire getSalaire(String matricule, String mois, String annee) throws SQLException {
        if (con == null || con.isClosed()) {
            connect();
        }
        String requete = "SELECT * FROM salaire WHERE matricule=? AND mois=? AND annee=?";
        try (PreparedStatement pstmt = con.prepareStatement(requete)) {
            pstmt.setString(1, matricule);
            pstmt.setString(2, mois);
            pstmt.setString(3, annee);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Salaire s = new Salaire(matricule, mois, annee, rs.getDouble("salaire_mensuel"));
                    s.setId(rs.getInt("id"));
                    s.setPrimes(rs.getDouble("primes"));
                    s.setGratification(rs.getDouble("gratification"));
                    s.setCnss(rs.getDouble("cnss"));
                    s.setIpr(rs.getDouble("ipr"));
                    s.setAutresRetenues(rs.getDouble("autres_retenues"));
                    java.sql.Date dc = rs.getDate("date_calcul");
                    if (dc != null) {
                        s.setDateCalcul(dc.toLocalDate());
                    }
                    return s;
                }
            }
        }
        return null;
    }

    // Opérations pour Prime
    public void ajouterPrime(Prime prime) throws SQLException {
        if (con == null || con.isClosed()) {
            connect();
        }
        String requete = "INSERT INTO prime (matricule, montant, type, motif, date_attribution, statut) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = con.prepareStatement(requete)) {
            pstmt.setString(1, prime.getMatriculePersonnel());
            pstmt.setDouble(2, prime.getMontant());
            pstmt.setString(3, prime.getType());
            pstmt.setString(4, prime.getMotif());
            pstmt.setDate(5, java.sql.Date.valueOf(prime.getDateAttribution()));
            pstmt.setString(6, prime.getStatut());
            pstmt.executeUpdate();
        }
    }

    public List<Prime> getPrimesPersonnel(String matricule) throws SQLException {
        if (con == null || con.isClosed()) {
            connect();
        }
        List<Prime> list = new ArrayList<>();
        String requete = "SELECT * FROM prime WHERE matricule=? AND statut='Approuvée'";
        try (PreparedStatement pstmt = con.prepareStatement(requete)) {
            pstmt.setString(1, matricule);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Prime p = new Prime(matricule, rs.getDouble("montant"), rs.getString("type"), rs.getString("motif"));
                    p.setId(rs.getInt("id"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    // Opérations pour Congé
    public void ajouterConge(Conge conge) throws SQLException {
        if (con == null || con.isClosed()) {
            connect();
        }
        String requete = "INSERT INTO conge (matricule, date_debut, date_fin, type, motif, statut) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = con.prepareStatement(requete)) {
            pstmt.setString(1, conge.getMatriculePersonnel());
            pstmt.setDate(2, java.sql.Date.valueOf(conge.getDateDebut()));
            pstmt.setDate(3, java.sql.Date.valueOf(conge.getDateFin()));
            pstmt.setString(4, conge.getType());
            pstmt.setString(5, conge.getMotif());
            pstmt.setString(6, conge.getStatut());
            pstmt.executeUpdate();
        }
    }

    public List<Conge> getCongesPersonnel(String matricule) throws SQLException {
        if (con == null || con.isClosed()) {
            connect();
        }
        List<Conge> list = new ArrayList<>();
        String requete = "SELECT * FROM conge WHERE matricule=? ORDER BY date_debut DESC";
        try (PreparedStatement pstmt = con.prepareStatement(requete)) {
            pstmt.setString(1, matricule);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Conge c = new Conge();
                    c.setId(rs.getInt("id"));
                    c.setMatriculePersonnel(matricule);
                    c.setDateDebut(rs.getDate("date_debut").toLocalDate());
                    c.setDateFin(rs.getDate("date_fin").toLocalDate());
                    c.setType(rs.getString("type"));
                    c.setMotif(rs.getString("motif"));
                    c.setStatut(rs.getString("statut"));
                    list.add(c);
                }
            }
        }
        return list;
    }
}
