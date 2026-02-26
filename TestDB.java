
import java.sql.*;

public class TestDB {

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/paie", "root", "");
            System.out.println("✓ Connexion réussie à la base de données!");

            // Vérifier les tables
            DatabaseMetaData dbm = conn.getMetaData();
            ResultSet tables = dbm.getTables(null, null, "%", new String[]{"TABLE"});
            System.out.println("\nTables disponibles:");
            while (tables.next()) {
                System.out.println("  - " + tables.getString("TABLE_NAME"));
            }
            conn.close();
        } catch (Exception e) {
            System.out.println("✗ Erreur de connexion: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
