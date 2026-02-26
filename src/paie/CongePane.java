package paie;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Panneau pour la gestion des congés
 */
public class CongePane extends BorderPane {

    private BDConnexion bd;
    private Main mainApp;
    private TableView<Conge> table;
    private ComboBox<Personnel> personnelCombo;
    private DatePicker dateDebutPicker, dateFinPicker;
    private ComboBox<String> typeCombo;
    private TextField motifField;
    private Label joursLabel;

    public CongePane(BDConnexion bd, Main mainApp) {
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

        Label titleLabel = new Label("Gestion des Congés");
        titleLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        personnelCombo = new ComboBox<>();
        personnelCombo.setPrefWidth(200);

        dateDebutPicker = new DatePicker(LocalDate.now());
        dateFinPicker = new DatePicker(LocalDate.now());

        typeCombo = new ComboBox<>();
        typeCombo.setItems(FXCollections.observableArrayList(
                "Congé payé",
                "Congé maladie",
                "Congé sans solde",
                "Congé familial",
                "Congé maternité"
        ));

        motifField = new TextField();
        motifField.setPromptText("Motif du congé");

        joursLabel = new Label("Nombre de jours: 1");
        joursLabel.setStyle("-fx-font-weight: bold;");

        // Listener pour calculer les jours
        dateFinPicker.setOnAction(e -> calculerJours());

        grid.add(new Label("Personnel:"), 0, 0);
        grid.add(personnelCombo, 1, 0);
        grid.add(new Label("Type Congé:"), 2, 0);
        grid.add(typeCombo, 3, 0);

        grid.add(new Label("Date Début:"), 0, 1);
        grid.add(dateDebutPicker, 1, 1);
        grid.add(new Label("Date Fin:"), 2, 1);
        grid.add(dateFinPicker, 3, 1);

        grid.add(new Label("Motif:"), 0, 2);
        grid.add(motifField, 1, 2, 3, 1);

        grid.add(joursLabel, 0, 3);

        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        Button addBtn = new Button("Demander Congé");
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

        TableColumn<Conge, String> matriculeCol = new TableColumn<>("Matricule");
        matriculeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMatriculePersonnel()));

        TableColumn<Conge, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getType()));

        TableColumn<Conge, LocalDate> debutCol = new TableColumn<>("Date Début");
        debutCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getDateDebut()));

        TableColumn<Conge, LocalDate> finCol = new TableColumn<>("Date Fin");
        finCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getDateFin()));

        TableColumn<Conge, Long> joursCol = new TableColumn<>("Jours");
        joursCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getNombreJours()));

        TableColumn<Conge, String> statutCol = new TableColumn<>("Statut");
        statutCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatut()));

        table.getColumns().addAll(matriculeCol, typeCol, debutCol, finCol, joursCol, statutCol);

        VBox.setVgrow(table, Priority.ALWAYS);

        vbox.getChildren().addAll(new Label("Congés"), table);

        return vbox;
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

    private void calculerJours() {
        LocalDate debut = dateDebutPicker.getValue();
        LocalDate fin = dateFinPicker.getValue();
        if (debut != null && fin != null && !fin.isBefore(debut)) {
            long jours = java.time.temporal.ChronoUnit.DAYS.between(debut, fin) + 1;
            joursLabel.setText("Nombre de jours: " + jours);
        }
    }

    private void ajouter() {
        try {
            Personnel p = personnelCombo.getValue();
            if (p == null || typeCombo.getValue() == null) {
                mainApp.updateStatus("Veuillez remplir tous les champs");
                return;
            }

            Conge conge = new Conge(
                    p.getMatricule(),
                    dateDebutPicker.getValue(),
                    dateFinPicker.getValue(),
                    typeCombo.getValue(),
                    motifField.getText()
            );

            bd.ajouterConge(conge);
            mainApp.updateStatus("Congé demandé");
            effacer();
            chargerConges();
        } catch (SQLException e) {
            mainApp.updateStatus("Erreur: " + e.getMessage());
        }
    }

    private void chargerConges() {
        try {
            Personnel p = personnelCombo.getValue();
            if (p != null) {
                List<Conge> list = bd.getCongesPersonnel(p.getMatricule());
                ObservableList<Conge> data = FXCollections.observableArrayList(list);
                table.setItems(data);
            }
        } catch (SQLException e) {
            mainApp.updateStatus("Erreur: " + e.getMessage());
        }
    }

    private void effacer() {
        dateDebutPicker.setValue(LocalDate.now());
        dateFinPicker.setValue(LocalDate.now());
        typeCombo.setValue(null);
        motifField.clear();
        joursLabel.setText("Nombre de jours: 1");
    }
}
