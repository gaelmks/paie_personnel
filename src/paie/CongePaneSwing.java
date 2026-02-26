package paie;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Panel Swing pour la gestion des congés
 */
public class CongePaneSwing extends JPanel {

    private BDConnexion bd;
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> matriculeCombo;
    private JTextField dateDebField, dateFinField, typeField, motifField;

    public CongePaneSwing(BDConnexion bd) {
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

        // Initialiser
        initializeMatriculeCombo();
        matriculeCombo.addActionListener(e -> loadCongesForPersonnel());
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 4, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Demande de Congé"));

        panel.add(new JLabel("Matricule:"));
        matriculeCombo = new JComboBox<>();
        panel.add(matriculeCombo);

        panel.add(new JLabel("Type:"));
        typeField = new JTextField();
        panel.add(typeField);

        panel.add(new JLabel("Motif:"));
        motifField = new JTextField();
        panel.add(motifField);

        panel.add(new JLabel("Date début (YYYY-MM-DD):"));
        dateDebField = new JTextField();
        panel.add(dateDebField);

        panel.add(new JLabel("Date fin (YYYY-MM-DD):"));
        dateFinField = new JTextField();
        panel.add(dateFinField);

        panel.add(new JLabel(""));

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Congés du personnel"));

        String[] columnNames = {"Matricule", "Type", "Début", "Fin", "Statut"};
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
        addBtn.addActionListener(e -> addConge());
        panel.add(addBtn);

        JButton refreshBtn = new JButton("Rafraîchir");
        refreshBtn.addActionListener(e -> loadCongesForPersonnel());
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

    private void loadCongesForPersonnel() {
        tableModel.setRowCount(0);
        if (matriculeCombo.getSelectedItem() != null) {
            try {
                String matricule = (String) matriculeCombo.getSelectedItem();
                List<Conge> conges = bd.getCongesPersonnel(matricule);
                for (Conge c : conges) {
                    tableModel.addRow(new Object[]{
                        c.getMatriculePersonnel(),
                        c.getType(),
                        c.getDateDebut(),
                        c.getDateFin(),
                        c.getStatut()
                    });
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void addConge() {
        try {
            if (matriculeCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un matricule", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String matricule = (String) matriculeCombo.getSelectedItem();
            String type = typeField.getText();
            String motif = motifField.getText();
            LocalDate dateDeb = LocalDate.parse(dateDebField.getText());
            LocalDate dateFin = LocalDate.parse(dateFinField.getText());

            Conge c = new Conge();
            c.setMatriculePersonnel(matricule);
            c.setType(type);
            c.setMotif(motif);
            c.setDateDebut(dateDeb);
            c.setDateFin(dateFin);
            c.setStatut("En attente");

            bd.ajouterConge(c);
            JOptionPane.showMessageDialog(this, "Congé ajouté avec succès", "Succès", JOptionPane.INFORMATION_MESSAGE);

            typeField.setText("");
            motifField.setText("");
            dateDebField.setText("");
            dateFinField.setText("");

            loadCongesForPersonnel();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
