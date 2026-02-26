package paie;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Panel Swing pour la gestion des salaires
 */
public class SalairePaneSwing extends JPanel {

    private BDConnexion bd;
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> matriculeCombo;
    private JComboBox<String> moisCombo;
    private JComboBox<String> anneeCombo;
    private JTextField salaireMensuelField, primesField, gratificationField;
    private JTextField cnssField, iprField, autresRetenuField;

    public SalairePaneSwing(BDConnexion bd) {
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
        initializeMoisCombo();
        initializeAnneeCombo();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 4, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Calcul de Salaire"));

        panel.add(new JLabel("Matricule:"));
        matriculeCombo = new JComboBox<>();
        panel.add(matriculeCombo);

        panel.add(new JLabel("Mois:"));
        moisCombo = new JComboBox<>();
        panel.add(moisCombo);

        panel.add(new JLabel("Année:"));
        anneeCombo = new JComboBox<>();
        panel.add(anneeCombo);

        panel.add(new JLabel("Salaire mensuel:"));
        salaireMensuelField = new JTextField();
        panel.add(salaireMensuelField);

        panel.add(new JLabel("Primes:"));
        primesField = new JTextField("0");
        panel.add(primesField);

        panel.add(new JLabel("Gratification:"));
        gratificationField = new JTextField("0");
        panel.add(gratificationField);

        panel.add(new JLabel("CNSS (calculé):"));
        cnssField = new JTextField("0");
        cnssField.setEditable(false);
        cnssField.setBackground(new Color(240, 240, 240));
        panel.add(cnssField);

        panel.add(new JLabel("IPR (calculé):"));
        iprField = new JTextField("0");
        iprField.setEditable(false);
        iprField.setBackground(new Color(240, 240, 240));
        panel.add(iprField);

        panel.add(new JLabel("Autres retenues:"));
        autresRetenuField = new JTextField("0");
        panel.add(autresRetenuField);

        panel.add(new JLabel(""));

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Salaires enregistrés"));

        String[] columnNames = {"Matricule", "Mois", "Année", "Salaire", "Primes", "Retenues"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton addBtn = new JButton("Enregistrer");
        addBtn.addActionListener(e -> addSalaire());
        panel.add(addBtn);

        JButton calcBtn = new JButton("Calculer Net");
        calcBtn.addActionListener(e -> calculateNet());
        panel.add(calcBtn);

        JButton refreshBtn = new JButton("Rafraîchir");
        refreshBtn.addActionListener(e -> {
            initializeMatriculeCombo();
            tableModel.setRowCount(0);
        });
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

    private void initializeMoisCombo() {
        String[] mois = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
            "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
        moisCombo.removeAllItems();
        for (String m : mois) {
            moisCombo.addItem(m);
        }
    }

    private void initializeAnneeCombo() {
        anneeCombo.removeAllItems();
        int anneeActuelle = LocalDate.now().getYear();
        for (int i = anneeActuelle - 5; i <= anneeActuelle; i++) {
            anneeCombo.addItem(String.valueOf(i));
        }
    }

    private void addSalaire() {
        try {
            if (matriculeCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un matricule", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String matricule = (String) matriculeCombo.getSelectedItem();
            String mois = (String) moisCombo.getSelectedItem();
            String annee = (String) anneeCombo.getSelectedItem();

            Salaire s = new Salaire(
                matricule,
                mois,
                annee,
                Double.parseDouble(salaireMensuelField.getText())
            );
            s.setPrimes(Double.parseDouble(primesField.getText()));
            s.setGratification(Double.parseDouble(gratificationField.getText()));
            s.setAutresRetenues(Double.parseDouble(autresRetenuField.getText()));
            s.calculerRetenues();

            bd.enregistrerSalaire(s);
            JOptionPane.showMessageDialog(this, "Salaire enregistré avec succès", "Succès", JOptionPane.INFORMATION_MESSAGE);

            tableModel.addRow(new Object[]{
                matricule,
                mois,
                annee,
                s.getSalaireMensuel(),
                s.getPrimes(),
                s.getCnss() + s.getIpr() + s.getAutresRetenues()
            });

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Remplissez tous les champs avec des nombres valides", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void calculateNet() {
        try {
            double salaire = Double.parseDouble(salaireMensuelField.getText());
            double primes = Double.parseDouble(primesField.getText());
            double gratification = Double.parseDouble(gratificationField.getText());
            double autres = Double.parseDouble(autresRetenuField.getText());

            Salaire s = new Salaire("", "", "", salaire);
            s.setPrimes(primes);
            s.setGratification(gratification);
            s.setAutresRetenues(autres);
            s.calculerRetenues();

            cnssField.setText(String.format("%.2f", s.getCnss()));
            iprField.setText(String.format("%.2f", s.getIpr()));

            double brut = s.getSalaireBrut();
            double retenues = s.getTotalRetenues();
            double net = s.getSalaireNet();

            JOptionPane.showMessageDialog(this,
                "Salaire brut: " + String.format("%.2f", brut) + " FC\n" +
                "CNSS (8%): " + String.format("%.2f", s.getCnss()) + " FC\n" +
                "IPR: " + String.format("%.2f", s.getIpr()) + " FC\n" +
                "Total retenues: " + String.format("%.2f", retenues) + " FC\n" +
                "Salaire net: " + String.format("%.2f", net) + " FC",
                "Calcul", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Remplissez tous les champs avec des nombres valides", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
