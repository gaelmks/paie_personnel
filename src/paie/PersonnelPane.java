package paie;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.SQLException;
import java.util.List;

/**
 * Panneau pour la gestion du personnel
 */
public class PersonnelPane extends BorderPane {

    private BDConnexion bd;
    private Main mainApp;
    private TableView<Personnel> table;
    private TextField matriculeField, nomField, posnomField, prenomField, telephoneField, mailField;
    private TextField fonctionField, salairemField;

    public PersonnelPane(BDConnexion bd, Main mainApp) {
        this.bd = bd;
        this.mainApp = mainApp;

        setTop(createFormPanel());
        setCenter(createTablePanel());

        chargerDonnees();
    }

    private VBox createFormPanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));
        vbox.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 0 0 1 0;");

        // Titre
        Label titleLabel = new Label("Ajouter/Modifier Personnel");
        titleLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        // Grille de formulaire
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        matriculeField = createTextField("Matricule");
        nomField = createTextField("Nom");
        posnomField = createTextField("Postnom");
        prenomField = createTextField("Prénom");
        fonctionField = createTextField("Fonction");
        telephoneField = createTextField("Téléphone");
        mailField = createTextField("Email");
        salairemField = createTextField("Salaire Mensuel");

        grid.add(new Label("Matricule:"), 0, 0);
        grid.add(matriculeField, 1, 0);
        grid.add(new Label("Nom:"), 2, 0);
        grid.add(nomField, 3, 0);

        grid.add(new Label("Postnom:"), 0, 1);
        grid.add(posnomField, 1, 1);
        grid.add(new Label("Prénom:"), 2, 1);
        grid.add(prenomField, 3, 1);

        grid.add(new Label("Fonction:"), 0, 2);
        grid.add(fonctionField, 1, 2);
        grid.add(new Label("Salaire Mensuel:"), 2, 2);
        grid.add(salairemField, 3, 2);

        grid.add(new Label("Téléphone:"), 0, 3);
        grid.add(telephoneField, 1, 3);
        grid.add(new Label("Email:"), 2, 3);
        grid.add(mailField, 3, 3);

        // Boutons
        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        Button addBtn = new Button("Ajouter");
        addBtn.setPrefWidth(100);
        addBtn.setStyle("-fx-font-size: 12;");
        addBtn.setOnAction(e -> ajouter());

        Button updateBtn = new Button("Modifier");
        updateBtn.setPrefWidth(100);
        updateBtn.setStyle("-fx-font-size: 12;");
        updateBtn.setOnAction(e -> modifier());

        Button clearBtn = new Button("Effacer");
        clearBtn.setPrefWidth(100);
        clearBtn.setStyle("-fx-font-size: 12;");
        clearBtn.setOnAction(e -> effacer());

        buttonBox.getChildren().addAll(addBtn, updateBtn, clearBtn);

        vbox.getChildren().addAll(titleLabel, grid, buttonBox);
        return vbox;
    }

    private VBox createTablePanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        table = new TableView<>();

        TableColumn<Personnel, String> matriculeCol = new TableColumn<>("Matricule");
        matriculeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMatricule()));

        TableColumn<Personnel, String> nomCol = new TableColumn<>("Nom Complet");
        nomCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNomComplet()));

        TableColumn<Personnel, String> fonctionCol = new TableColumn<>("Fonction");
        fonctionCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFonction()));

        TableColumn<Personnel, String> telephoneCol = new TableColumn<>("Téléphone");
        telephoneCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getTelephone()));

        TableColumn<Personnel, String> mailCol = new TableColumn<>("Email");
        mailCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMail()));

        TableColumn<Personnel, Double> salaireCol = new TableColumn<>("Salaire");
        salaireCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getSalaireMensuel()).asObject());

        table.getColumns().addAll(matriculeCol, nomCol, fonctionCol, telephoneCol, mailCol, salaireCol);

        VBox.setVgrow(table, Priority.ALWAYS);

        vbox.getChildren().addAll(
                new Label("Liste du Personnel"),
                table
        );

        return vbox;
    }

    private TextField createTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        return tf;
    }

    private void ajouter() {
        try {
            Personnel p = new Personnel(
                    matriculeField.getText(),
                    nomField.getText(),
                    posnomField.getText(),
                    prenomField.getText(),
                    fonctionField.getText(),
                    telephoneField.getText(),
                    mailField.getText(),
                    Double.parseDouble(salairemField.getText()),
                    java.time.LocalDate.now().toString()
            );

            bd.ajouterPersonnel(p);
            mainApp.updateStatus("Personnel ajouté avec succès");
            chargerDonnees();
            effacer();
        } catch (SQLException | NumberFormatException e) {
            mainApp.updateStatus("Erreur: " + e.getMessage());
        }
    }

    private void modifier() {
        try {
            Personnel p = table.getSelectionModel().getSelectedItem();
            if (p != null) {
                p.setNom(nomField.getText());
                p.setPostnom(posnomField.getText());
                p.setPrenom(prenomField.getText());
                p.setFonction(fonctionField.getText());
                p.setTelephone(telephoneField.getText());
                p.setMail(mailField.getText());
                p.setSalaireMensuel(Double.parseDouble(salairemField.getText()));

                bd.mettreAJourPersonnel(p);
                mainApp.updateStatus("Personnel modifié avec succès");
                chargerDonnees();
                effacer();
            } else {
                mainApp.updateStatus("Veuillez sélectionner un personnel");
            }
        } catch (SQLException | NumberFormatException e) {
            mainApp.updateStatus("Erreur: " + e.getMessage());
        }
    }

    private void effacer() {
        matriculeField.clear();
        nomField.clear();
        posnomField.clear();
        prenomField.clear();
        fonctionField.clear();
        telephoneField.clear();
        mailField.clear();
        salairemField.clear();
    }

    private void chargerDonnees() {
        try {
            List<Personnel> list = bd.getListePersonnel();
            ObservableList<Personnel> data = FXCollections.observableArrayList(list);
            table.setItems(data);
            mainApp.updateStatus("Personnel chargé: " + list.size() + " entrées");
        } catch (SQLException e) {
            mainApp.updateStatus("Erreur lors du chargement: " + e.getMessage());
        }
    }
}
