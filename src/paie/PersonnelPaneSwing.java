package paie;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel Swing pour la gestion du personnel
 */
public class PersonnelPaneSwing extends JPanel {

    private BDConnexion bd;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField matriculeField, nomField, posnomField, prenomField, fonctionField;
    private JTextField telephoneField, mailField, salairesField, dateEmbaucheField;

    public PersonnelPaneSwing(BDConnexion bd) {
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

        // Charger les données
        loadData();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 4, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Nouveau Personnel"));

        panel.add(new JLabel("Matricule:"));
        matriculeField = new JTextField();
        panel.add(matriculeField);

        panel.add(new JLabel("Nom:"));
        nomField = new JTextField();
        panel.add(nomField);

        panel.add(new JLabel("Post-nom:"));
        posnomField = new JTextField();
        panel.add(posnomField);

        panel.add(new JLabel("Prénom:"));
        prenomField = new JTextField();
        panel.add(prenomField);

        panel.add(new JLabel("Fonction:"));
        fonctionField = new JTextField();
        panel.add(fonctionField);

        panel.add(new JLabel("Téléphone:"));
        telephoneField = new JTextField();
        panel.add(telephoneField);

        panel.add(new JLabel("Mail:"));
        mailField = new JTextField();
        panel.add(mailField);

        panel.add(new JLabel("Salaire mensuel:"));
        salairesField = new JTextField();
        panel.add(salairesField);

        panel.add(new JLabel("Date embauche (YYYY-MM-DD):"));
        dateEmbaucheField = new JTextField();
        panel.add(dateEmbaucheField);

        panel.add(new JLabel(""));

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Liste du Personnel"));

        String[] columnNames = {"Matricule", "Nom", "Post-nom", "Prénom", "Fonction", "Salaire"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> loadFormFromTable());

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton addBtn = new JButton("Ajouter");
        addBtn.addActionListener(e -> addPersonnel());
        panel.add(addBtn);

        JButton updateBtn = new JButton("Modifier");
        updateBtn.addActionListener(e -> updatePersonnel());
        panel.add(updateBtn);

        JButton deleteBtn = new JButton("Supprimer");
        deleteBtn.addActionListener(e -> deletePersonnel());
        panel.add(deleteBtn);

        JButton clearBtn = new JButton("Effacer");
        clearBtn.addActionListener(e -> clearForm());
        panel.add(clearBtn);

        JButton refreshBtn = new JButton("Rafraîchir");
        refreshBtn.addActionListener(e -> loadData());
        panel.add(refreshBtn);

        return panel;
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try {
            List<Personnel> list = bd.getListePersonnel();
            for (Personnel p : list) {
                tableModel.addRow(new Object[]{
                    p.getMatricule(),
                    p.getNom(),
                    p.getPostnom(),
                    p.getPrenom(),
                    p.getFonction(),
                    p.getSalaireMensuel()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFormFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            try {
                String matricule = (String) table.getValueAt(row, 0);
                Personnel p = bd.getPersonnel(matricule);
                if (p != null) {
                    matriculeField.setText(p.getMatricule());
                    nomField.setText(p.getNom());
                    posnomField.setText(p.getPostnom());
                    prenomField.setText(p.getPrenom());
                    fonctionField.setText(p.getFonction());
                    telephoneField.setText(p.getTelephone());
                    mailField.setText(p.getMail());
                    salairesField.setText(String.valueOf(p.getSalaireMensuel()));
                    dateEmbaucheField.setText(p.getDateEmbauche());
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void addPersonnel() {
        try {
            if (matriculeField.getText().isEmpty() || nomField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Remplissez au moins le matricule et le nom", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Personnel p = new Personnel(
                matriculeField.getText(),
                nomField.getText(),
                posnomField.getText(),
                prenomField.getText(),
                fonctionField.getText(),
                telephoneField.getText(),
                mailField.getText(),
                Double.parseDouble(salairesField.getText()),
                dateEmbaucheField.getText()
            );

            bd.ajouterPersonnel(p);
            JOptionPane.showMessageDialog(this, "Personnel ajouté avec succès", "Succès", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Le salaire doit être un nombre", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePersonnel() {
        try {
            if (matriculeField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un personnel à modifier", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Personnel p = new Personnel(
                matriculeField.getText(),
                nomField.getText(),
                posnomField.getText(),
                prenomField.getText(),
                fonctionField.getText(),
                telephoneField.getText(),
                mailField.getText(),
                Double.parseDouble(salairesField.getText()),
                dateEmbaucheField.getText()
            );

            bd.mettreAJourPersonnel(p);
            JOptionPane.showMessageDialog(this, "Personnel modifié avec succès", "Succès", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePersonnel() {
        try {
            if (matriculeField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un personnel à supprimer", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Êtes-vous sûr de vouloir supprimer ce personnel?", "Confirmation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                bd.supprimerPersonnel(matriculeField.getText());
                JOptionPane.showMessageDialog(this, "Personnel supprimé avec succès", "Succès", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadData();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        matriculeField.setText("");
        nomField.setText("");
        posnomField.setText("");
        prenomField.setText("");
        fonctionField.setText("");
        telephoneField.setText("");
        mailField.setText("");
        salairesField.setText("");
        dateEmbaucheField.setText("");
        table.clearSelection();
    }
}
