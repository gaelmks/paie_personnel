package paie;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.SQLException;
import java.util.List;

/**
 * Panneau pour le calcul des salaires
 */
public class SalairePane extends BorderPane {

    private BDConnexion bd;
    private Main mainApp;
    private TableView<Salaire> table;
    private ComboBox<Personnel> personnelCombo;
    private ComboBox<String> moisCombo;
    private ComboBox<String> anneeCombo;
    private TextField primesField, gratificationField;
    private Label salaireNetLabel;

    public SalairePane(BDConnexion bd, Main mainApp) {
        this.bd = bd;
        this.mainApp = mainApp;

        setTop(createFormPanel());
        setCenter(createTablePanel());

        chargerPersonnels();
    }

    private VBox createFormPanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));
        vbox.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 0 0 1 0;");

        Label titleLabel = new Label("Calcul des Salaires");
        titleLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        // Sélection du personnel
        personnelCombo = new ComboBox<>();
        personnelCombo.setPrefWidth(200);

        // Mois
        moisCombo = new ComboBox<>();
        moisCombo.setItems(FXCollections.observableArrayList(
                "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
        ));

        // Année
        anneeCombo = new ComboBox<>();
        int year = java.time.LocalDate.now().getYear();
        anneeCombo.setItems(FXCollections.observableArrayList(
                String.valueOf(year - 2), String.valueOf(year - 1), String.valueOf(year), String.valueOf(year + 1)
        ));
        anneeCombo.setValue(String.valueOf(year));

        primesField = createTextField("Primes");
        gratificationField = createTextField("Gratification");

        salaireNetLabel = new Label("Salaire Net: 0 FC");
        salaireNetLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

        grid.add(new Label("Personnel:"), 0, 0);
        grid.add(personnelCombo, 1, 0);
        grid.add(new Label("Mois:"), 2, 0);
        grid.add(moisCombo, 3, 0);

        grid.add(new Label("Année:"), 0, 1);
        grid.add(anneeCombo, 1, 1);
        grid.add(new Label("Primes:"), 2, 1);
        grid.add(primesField, 3, 1);

        grid.add(new Label("Gratification:"), 0, 2);
        grid.add(gratificationField, 1, 2);
        grid.add(salaireNetLabel, 2, 2, 2, 1);

        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        Button calculateBtn = new Button("Calculer");
        calculateBtn.setPrefWidth(120);
        calculateBtn.setOnAction(e -> calculer());

        Button saveBtn = new Button("Enregistrer");
        saveBtn.setPrefWidth(120);
        saveBtn.setOnAction(e -> enregistrer());

        buttonBox.getChildren().addAll(calculateBtn, saveBtn);

        vbox.getChildren().addAll(titleLabel, grid, buttonBox);
        return vbox;
    }

    private VBox createTablePanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        table = new TableView<>();

        TableColumn<Salaire, String> matriculeCol = new TableColumn<>("Matricule");
        matriculeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMatriculePersonnel()));

        TableColumn<Salaire, String> moisCol = new TableColumn<>("Mois");
        moisCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMois()));

        TableColumn<Salaire, Double> salaireBrutCol = new TableColumn<>("Salaire Brut");
        salaireBrutCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getSalaireBrut()).asObject());

        TableColumn<Salaire, Double> cnssCol = new TableColumn<>("CNSS");
        cnssCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getCnss()).asObject());

        TableColumn<Salaire, Double> iprCol = new TableColumn<>("IPR");
        iprCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getIpr()).asObject());

        TableColumn<Salaire, Double> salaireNetCol = new TableColumn<>("Salaire Net");
        salaireNetCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getSalaireNet()).asObject());

        table.getColumns().addAll(matriculeCol, moisCol, salaireBrutCol, cnssCol, iprCol, salaireNetCol);

        VBox.setVgrow(table, Priority.ALWAYS);

        vbox.getChildren().addAll(new Label("Salaires"), table);

        return vbox;
    }

    private TextField createTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setText("0");
        return tf;
    }

    private void chargerPersonnels() {
        try {
            List<Personnel> list = bd.getListePersonnel();
            ObservableList<Personnel> data = FXCollections.observableArrayList(list);
            personnelCombo.setItems(data);
        } catch (SQLException e) {
            mainApp.updateStatus("Erreur: " + e.getMessage());
        }
    }

    private void calculer() {
        try {
            Personnel p = personnelCombo.getValue();
            if (p == null) {
                mainApp.updateStatus("Veuillez sélectionner un personnel");
                return;
            }

            Salaire s = new Salaire(p.getMatricule(), moisCombo.getValue(), anneeCombo.getValue(), p.getSalaireMensuel());
            s.setPrimes(Double.parseDouble(primesField.getText()));
            s.setGratification(Double.parseDouble(gratificationField.getText()));
            s.calculerRetenues();

            salaireNetLabel.setText(String.format("Salaire Net: %.2f FC", s.getSalaireNet()));

            // Afficher dans la table
            ObservableList<Salaire> data = FXCollections.observableArrayList(s);
            table.setItems(data);

            mainApp.updateStatus("Calcul effectué");
        } catch (NumberFormatException e) {
            mainApp.updateStatus("Erreur: Veuillez vérifier les montants");
        }
    }

    private void enregistrer() {
        try {
            ObservableList<Salaire> items = table.getItems();
            if (items.isEmpty()) {
                mainApp.updateStatus("Veuillez d'abord calculer le salaire");
                return;
            }

            for (Salaire s : items) {
                bd.enregistrerSalaire(s);
            }

            mainApp.updateStatus("Salaire enregistré");
            effacer();
        } catch (SQLException e) {
            mainApp.updateStatus("Erreur: " + e.getMessage());
        }
    }

    private void effacer() {
        primesField.setText("0");
        gratificationField.setText("0");
        salaireNetLabel.setText("Salaire Net: 0 FC");
        table.getItems().clear();
    }
}
