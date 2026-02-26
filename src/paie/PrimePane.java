package paie;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.SQLException;
import java.util.List;

/**
 * Panneau pour la gestion des primes
 */
public class PrimePane extends BorderPane {

    private BDConnexion bd;
    private Main mainApp;
    private TableView<Prime> table;
    private ComboBox<Personnel> personnelCombo;
    private TextField montantField, typeField, motifField;

    public PrimePane(BDConnexion bd, Main mainApp) {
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

        Label titleLabel = new Label("Attribution de Primes");
        titleLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        personnelCombo = new ComboBox<>();
        personnelCombo.setPrefWidth(200);

        montantField = createTextField("Montant Prime");
        typeField = createTextField("Type Prime");
        motifField = createTextField("Motif");

        grid.add(new Label("Personnel:"), 0, 0);
        grid.add(personnelCombo, 1, 0);
        grid.add(new Label("Type Prime:"), 2, 0);
        grid.add(typeField, 3, 0);

        grid.add(new Label("Montant:"), 0, 1);
        grid.add(montantField, 1, 1);
        grid.add(new Label("Motif:"), 2, 1);
        grid.add(motifField, 3, 1);

        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        Button addBtn = new Button("Ajouter Prime");
        addBtn.setPrefWidth(120);
        addBtn.setOnAction(e -> ajouter());

        Button clearBtn = new Button("Effacer");
        clearBtn.setPrefWidth(120);
        clearBtn.setOnAction(e -> effacer());

        buttonBox.getChildren().addAll(addBtn, clearBtn);

        vbox.getChildren().addAll(titleLabel, grid, buttonBox);
        return vbox;
    }

    private VBox createTablePanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        table = new TableView<>();

        TableColumn<Prime, String> matriculeCol = new TableColumn<>("Matricule");
        matriculeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMatriculePersonnel()));

        TableColumn<Prime, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getType()));

        TableColumn<Prime, Double> montantCol = new TableColumn<>("Montant");
        montantCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getMontant()).asObject());

        TableColumn<Prime, String> motifCol = new TableColumn<>("Motif");
        motifCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMotif()));

        TableColumn<Prime, String> statutCol = new TableColumn<>("Statut");
        statutCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatut()));

        table.getColumns().addAll(matriculeCol, typeCol, montantCol, motifCol, statutCol);

        VBox.setVgrow(table, Priority.ALWAYS);

        vbox.getChildren().addAll(new Label("Primes"), table);

        return vbox;
    }

    private TextField createTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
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

    private void ajouter() {
        try {
            Personnel p = personnelCombo.getValue();
            if (p == null) {
                mainApp.updateStatus("Veuillez sélectionner un personnel");
                return;
            }

            Prime prime = new Prime(
                    p.getMatricule(),
                    Double.parseDouble(montantField.getText()),
                    typeField.getText(),
                    motifField.getText()
            );

            bd.ajouterPrime(prime);
            mainApp.updateStatus("Prime ajoutée");
            effacer();
            chargerPrimes();
        } catch (SQLException | NumberFormatException e) {
            mainApp.updateStatus("Erreur: " + e.getMessage());
        }
    }

    private void chargerPrimes() {
        try {
            Personnel p = personnelCombo.getValue();
            if (p != null) {
                List<Prime> list = bd.getPrimesPersonnel(p.getMatricule());
                ObservableList<Prime> data = FXCollections.observableArrayList(list);
                table.setItems(data);
            }
        } catch (SQLException e) {
            mainApp.updateStatus("Erreur: " + e.getMessage());
        }
    }

    private void effacer() {
        montantField.clear();
        typeField.clear();
        motifField.clear();
    }
}
