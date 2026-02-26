package paie;

import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Panneau Swing pour afficher et imprimer les bulletins de paie.
 */
public class BulletinPaneSwing extends JPanel {

    private final BDConnexion bd;
    private final MainSwing mainFrame;
    private JComboBox<String> matriculeCombo;
    private JComboBox<String> moisCombo;
    private JComboBox<String> anneeCombo;
    private JTextArea bulletinArea;
    private Salaire salaireActuel;
    private Personnel personnelActuel;

    public BulletinPaneSwing(BDConnexion bd, MainSwing mainFrame) {
        this.bd = bd;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createFormPanel(), BorderLayout.NORTH);
        add(createBulletinPanel(), BorderLayout.CENTER);

        chargerPersonnels();
        initMoisAnnee();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Sélection"));

        panel.add(new JLabel("Matricule:"));
        matriculeCombo = new JComboBox<>();
        matriculeCombo.setPreferredSize(new Dimension(120, 25));
        matriculeCombo.addActionListener(e -> rafraichir());
        panel.add(matriculeCombo);

        panel.add(new JLabel("Mois:"));
        moisCombo = new JComboBox<>();
        moisCombo.setPreferredSize(new Dimension(120, 25));
        moisCombo.addActionListener(e -> rafraichir());
        panel.add(moisCombo);

        panel.add(new JLabel("Année:"));
        anneeCombo = new JComboBox<>();
        anneeCombo.setPreferredSize(new Dimension(80, 25));
        anneeCombo.addActionListener(e -> rafraichir());
        panel.add(anneeCombo);

        JButton afficherBtn = new JButton("Afficher");
        afficherBtn.addActionListener(e -> afficherBulletin());
        panel.add(afficherBtn);

        JButton imprimerBtn = new JButton("Imprimer");
        imprimerBtn.addActionListener(e -> imprimer());
        panel.add(imprimerBtn);

        return panel;
    }

    private JPanel createBulletinPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Bulletin de paie"));

        bulletinArea = new JTextArea(20, 60);
        bulletinArea.setEditable(false);
        bulletinArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        bulletinArea.setMargin(new Insets(8, 8, 8, 8));
        panel.add(new JScrollPane(bulletinArea), BorderLayout.CENTER);

        return panel;
    }

    private void chargerPersonnels() {
        matriculeCombo.removeAllItems();
        try {
            for (Personnel p : bd.getListePersonnel()) {
                matriculeCombo.addItem(p.getMatricule());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initMoisAnnee() {
        String[] mois = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
        moisCombo.removeAllItems();
        for (String m : mois) {
            moisCombo.addItem(m);
        }
        int year = LocalDate.now().getYear();
        anneeCombo.removeAllItems();
        for (int i = year - 2; i <= year + 1; i++) {
            anneeCombo.addItem(String.valueOf(i));
        }
        anneeCombo.setSelectedItem(String.valueOf(year));
    }

    private void rafraichir() {
        if (moisCombo.getSelectedItem() != null && anneeCombo.getSelectedItem() != null) {
            afficherBulletin();
        }
    }

    private void afficherBulletin() {
        try {
            String matricule = (String) matriculeCombo.getSelectedItem();
            String mois = (String) moisCombo.getSelectedItem();
            String annee = (String) anneeCombo.getSelectedItem();

            if (matricule == null || mois == null || annee == null) {
                bulletinArea.setText("Veuillez sélectionner le personnel, le mois et l'année.");
                return;
            }

            personnelActuel = bd.getPersonnel(matricule);
            salaireActuel = bd.getSalaire(matricule, mois, annee);

            if (personnelActuel == null) {
                bulletinArea.setText("Personnel introuvable.");
                return;
            }
            if (salaireActuel == null) {
                bulletinArea.setText("Aucun salaire trouvé pour " + mois + " " + annee + ".");
                return;
            }

            String bulletin = construireTexteBulletin();
            bulletinArea.setText(bulletin);

            if (mainFrame != null) {
                mainFrame.updateStatus("Bulletin affiché - " + personnelActuel.getNomComplet() + " " + mois + " " + annee);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String construireTexteBulletin() {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════\n");
        sb.append("                    BULLETIN DE PAIE\n");
        sb.append("═══════════════════════════════════════════════════════════\n\n");

        sb.append("PÉRIODE: ").append(salaireActuel.getMois()).append(" ").append(salaireActuel.getAnnee()).append("\n");
        sb.append("DATE D'ÉDITION: ").append(LocalDate.now()).append("\n\n");

        sb.append("─── INFORMATIONS PERSONNELLES ───\n");
        sb.append("Nom: ").append(personnelActuel.getNomComplet()).append("\n");
        sb.append("Matricule: ").append(personnelActuel.getMatricule()).append("\n");
        sb.append("Fonction: ").append(personnelActuel.getFonction()).append("\n\n");

        sb.append("─── RÉMUNÉRATION ───\n");
        sb.append(String.format("Salaire de base:        %12.2f FC\n", salaireActuel.getSalaireMensuel()));
        sb.append(String.format("Primes:                 %12.2f FC\n", salaireActuel.getPrimes()));
        sb.append(String.format("Gratifications:         %12.2f FC\n", salaireActuel.getGratification()));
        sb.append(String.format("Salaire Brut:           %12.2f FC\n\n", salaireActuel.getSalaireBrut()));

        sb.append("─── RETENUES ───\n");
        sb.append(String.format("CNSS (8%%):              %12.2f FC\n", salaireActuel.getCnss()));
        sb.append(String.format("IPR:                    %12.2f FC\n", salaireActuel.getIpr()));
        sb.append(String.format("Autres retenues:        %12.2f FC\n", salaireActuel.getAutresRetenues()));
        sb.append(String.format("Retenues totales:       %12.2f FC\n\n", salaireActuel.getTotalRetenues()));

        sb.append("═══════════════════════════════════════════════════════════\n");
        sb.append(String.format("SALAIRE NET:            %12.2f FC\n", salaireActuel.getSalaireNet()));
        sb.append("═══════════════════════════════════════════════════════════\n\n");

        sb.append("Signature: ___________________     Paraphe: ___________________\n");
        return sb.toString();
    }

    private void imprimer() {
        String texte = bulletinArea.getText();
        if (texte == null || texte.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez d'abord afficher un bulletin.", "Imprimer", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName("Bulletin de paie - " + (personnelActuel != null ? personnelActuel.getNomComplet() : ""));

            job.setPrintable((graphics, pageFormat, pageIndex) -> {
                if (pageIndex > 0) {
                    return Printable.NO_SUCH_PAGE;
                }
                Graphics2D g2 = (Graphics2D) graphics;
                g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

                Font font = new Font(Font.MONOSPACED, Font.PLAIN, 10);
                g2.setFont(font);
                FontMetrics fm = g2.getFontMetrics();
                int lineHeight = fm.getHeight();
                int y = lineHeight;
                int maxHeight = (int) pageFormat.getImageableHeight();

                for (String line : texte.split("\n")) {
                    if (y + lineHeight > maxHeight) break;
                    g2.drawString(line, 0, y);
                    y += lineHeight;
                }

                return Printable.PAGE_EXISTS;
            });

            if (job.printDialog()) {
                job.print();
                if (mainFrame != null) {
                    mainFrame.updateStatus("Bulletin envoyé à l'impression.");
                }
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Erreur d'impression: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
