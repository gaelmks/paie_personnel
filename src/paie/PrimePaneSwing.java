package paie;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Panel Swing pour la gestion des primes
 */
public class PrimePaneSwing extends JPanel {

    private BDConnexion bd;
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> matriculeCombo;
    private JTextField montantField, typeField, motifField, dateField;

    public PrimePaneSwing(BDConnexion bd) {
        this.bd = bd;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel de formulaire
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.NORTH);

        // Panel de tableau
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // Panel de boutons
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);

        // Initialiser les combos
        initializeMatriculeCombo();
        loadData();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 4, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Attribution de Prime"));

        panel.add(new JLabel("Matricule:"));
        matriculeCombo = new JComboBox<>();
        panel.add(matriculeCombo);

        panel.add(new JLabel("Montant:"));
        montantField = new JTextField();
        panel.add(montantField);

        panel.add(new JLabel("Type:"));
        typeField = new JTextField();
        panel.add(typeField);

        panel.add(new JLabel("Motif:"));
        motifField = new JTextField();
        panel.add(motifField);

        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        dateField = new JTextField(LocalDate.now().toString());
        panel.add(dateField);

        panel.add(new JLabel(""));

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Primes approuvées"));

        String[] columnNames = {"Matricule", "Type", "Montant", "Motif", "Date"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton addBtn = new JButton("Ajouter");
        addBtn.addActionListener(e -> addPrime());
        panel.add(addBtn);

        JButton refreshBtn = new JButton("Rafraîchir");
        refreshBtn.addActionListener(e -> loadData());
        panel.add(refreshBtn);

        return panel;
    }

    private void initializeMatriculeCombo() {
        matriculeCombo.removeAllItems();
        try {
            for (Personnel p : bd.getListePersonnel()) {
                matriculeCombo.addItem(p.getMatricule());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try {
            // Charger toutes les primes approuvées
            String requete = "SELECT * FROM prime WHERE statut='Approuvée' ORDER BY date_attribution DESC";
            java.sql.Connection con = bd.connect();
            try (java.sql.Statement st = con.createStatement();
                 java.sql.ResultSet rs = st.executeQuery(requete)) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getString("matricule"),
                        rs.getString("type"),
                        rs.getDouble("montant"),
                        rs.getString("motif"),
                        rs.getDate("date_attribution")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addPrime() {
        try {
            if (matriculeCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un matricule", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String matricule = (String) matriculeCombo.getSelectedItem();
            double montant = Double.parseDouble(montantField.getText());
            String type = typeField.getText();
            String motif = motifField.getText();
            LocalDate date = LocalDate.parse(dateField.getText());

            Prime p = new Prime(matricule, montant, type, motif);
            p.setDateAttribution(date);
            p.setStatut("Approuvée");

            bd.ajouterPrime(p);
            JOptionPane.showMessageDialog(this, "Prime ajoutée avec succès", "Succès", JOptionPane.INFORMATION_MESSAGE);

            tableModel.addRow(new Object[]{
                matricule,
                type,
                montant,
                motif,
                date
            });

            montantField.setText("");
            typeField.setText("");
            motifField.setText("");
            dateField.setText(LocalDate.now().toString());

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Montant doit être un nombre", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
