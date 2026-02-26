package paie;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.print.PrinterJob;
import javafx.scene.transform.Scale;
import java.sql.SQLException;
import java.util.List;

/**
 * Panneau pour l'affichage et impression des bulletins de paie
 */
public class BulletinPane extends BorderPane {

    private BDConnexion bd;
    private Main mainApp;
    private ComboBox<Personnel> personnelCombo;
    private ComboBox<String> moisCombo;
    private ComboBox<String> anneeCombo;
    private TextArea bulletinArea;
    private Salaire salaireActuel;

    public BulletinPane(BDConnexion bd, Main mainApp) {
        this.bd = bd;
        this.mainApp = mainApp;

        setTop(createFormPanel());
        setCenter(createBulletinPanel());

        chargerPersonnels();
    }

    private VBox createFormPanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));
        vbox.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 0 0 1 0;");

        Label titleLabel = new Label("Bulletins de Paie");
        titleLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        personnelCombo = new ComboBox<>();
        personnelCombo.setPrefWidth(200);
        personnelCombo.setOnAction(e -> rafraichir());

        moisCombo = new ComboBox<>();
        moisCombo.setItems(FXCollections.observableArrayList(
                "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
        ));
        moisCombo.setOnAction(e -> rafraichir());

        anneeCombo = new ComboBox<>();
        int year = java.time.LocalDate.now().getYear();
        anneeCombo.setItems(FXCollections.observableArrayList(
                String.valueOf(year - 2), String.valueOf(year - 1), String.valueOf(year), String.valueOf(year + 1)
        ));
        anneeCombo.setValue(String.valueOf(year));
        anneeCombo.setOnAction(e -> rafraichir());

        grid.add(new Label("Personnel:"), 0, 0);
        grid.add(personnelCombo, 1, 0);
        grid.add(new Label("Mois:"), 2, 0);
        grid.add(moisCombo, 3, 0);

        grid.add(new Label("Année:"), 0, 1);
        grid.add(anneeCombo, 1, 1);

        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        Button viewBtn = new Button("Afficher");
        viewBtn.setPrefWidth(100);
        viewBtn.setOnAction(e -> afficherBulletin());

        Button printBtn = new Button("Imprimer");
        printBtn.setPrefWidth(100);
        printBtn.setOnAction(e -> imprimer());

        Button exportBtn = new Button("Exporter PDF");
        exportBtn.setPrefWidth(100);
        exportBtn.setOnAction(e -> exporterPDF());

        buttonBox.getChildren().addAll(viewBtn, printBtn, exportBtn);

        vbox.getChildren().addAll(titleLabel, grid, buttonBox);
        return vbox;
    }

    private VBox createBulletinPanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        bulletinArea = new TextArea();
        bulletinArea.setEditable(false);
        bulletinArea.setWrapText(true);
        bulletinArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 11;");

        VBox.setVgrow(bulletinArea, Priority.ALWAYS);

        vbox.getChildren().addAll(new Label("Bulletin"), bulletinArea);

        return vbox;
    }

    private void chargerPersonnels() {
        try {
            List<Personnel> list = bd.getListePersonnel();
            ObservableList<Personnel> data = FXCollections.observableArrayList(list);
            personnelCombo.setItems(data);
            if (!list.isEmpty()) {
                personnelCombo.setValue(list.get(0));
            }
        } catch (SQLException e) {
            mainApp.updateStatus("Erreur: " + e.getMessage());
        }
    }

    private void rafraichir() {
        if (moisCombo.getValue() != null && anneeCombo.getValue() != null) {
            afficherBulletin();
        }
    }

    private void afficherBulletin() {
        try {
            Personnel p = personnelCombo.getValue();
            String mois = moisCombo.getValue();
            String annee = anneeCombo.getValue();

            if (p == null || mois == null || annee == null) {
                bulletinArea.setText("Veuillez sélectionner toutes les informations");
                return;
            }

            salaireActuel = bd.getSalaire(p.getMatricule(), mois, annee);

            if (salaireActuel == null) {
                bulletinArea.setText("Aucun salaire trouvé pour cette période");
                return;
            }

            StringBuilder bulletin = new StringBuilder();
            bulletin.append("═══════════════════════════════════════════════════════════\n");
            bulletin.append("                    BULLETIN DE PAIE\n");
            bulletin.append("═══════════════════════════════════════════════════════════\n\n");

            bulletin.append("PÉRIODE: ").append(mois).append(" ").append(annee).append("\n");
            bulletin.append("DATE D'ÉDITION: ").append(java.time.LocalDate.now()).append("\n\n");

            bulletin.append("─── INFORMATIONS PERSONNELLES ───\n");
            bulletin.append("Nom: ").append(p.getNomComplet()).append("\n");
            bulletin.append("Matricule: ").append(p.getMatricule()).append("\n");
            bulletin.append("Fonction: ").append(p.getFonction()).append("\n\n");

            bulletin.append("─── RÉMUNÉRATION ───\n");
            bulletin.append(String.format("Salaire de base:        %12.2f FC\n", salaireActuel.getSalaireMensuel()));
            bulletin.append(String.format("Primes:                 %12.2f FC\n", salaireActuel.getPrimes()));
            bulletin.append(String.format("Gratifications:         %12.2f FC\n", salaireActuel.getGratification()));
            bulletin.append(String.format("Salaire Brut:           %12.2f FC\n\n", salaireActuel.getSalaireBrut()));

            bulletin.append("─── RETENUES ───\n");
            bulletin.append(String.format("CNSS (8%):              %12.2f FC\n", salaireActuel.getCnss()));
            bulletin.append(String.format("IPR:                    %12.2f FC\n", salaireActuel.getIpr()));
            bulletin.append(String.format("Autres retenues:        %12.2f FC\n", salaireActuel.getAutresRetenues()));
            bulletin.append(String.format("Retenues totales:       %12.2f FC\n\n", salaireActuel.getTotalRetenues()));

            bulletin.append("═══════════════════════════════════════════════════════════\n");
            bulletin.append(String.format("SALAIRE NET:            %12.2f FC\n", salaireActuel.getSalaireNet()));
            bulletin.append("═══════════════════════════════════════════════════════════\n\n");

            bulletin.append("Signature: ___________________     Paraphe: ___________________\n");

            bulletinArea.setText(bulletin.toString());
            mainApp.updateStatus("Bulletin affiché");
        } catch (SQLException e) {
            mainApp.updateStatus("Erreur: " + e.getMessage());
        }
    }

    private void imprimer() {
        if (bulletinArea.getText().isEmpty()) {
            mainApp.updateStatus("Veuillez d'abord afficher un bulletin");
            return;
        }

        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null) {
            job.getJobSettings().setJobName("Bulletin de paie");
            if (job.showPrintDialog(null)) {
                job.endJob();
                mainApp.updateStatus("Bulletin imprimé");
            }
        }
    }

    private void exporterPDF() {
        mainApp.updateStatus("Fonction d'export PDF à implémenter avec iText ou Apache PDFBox");
    }
}
