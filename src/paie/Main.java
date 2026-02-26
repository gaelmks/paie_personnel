package paie;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.SQLException;
import java.util.List;

/**
 * Classe principale avec interface graphique JavaFX
 *
 * @author Gaelm
 */
public class Main extends Application {

    private BDConnexion bd;
    private TabPane tabPane;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        try {
            bd = new BDConnexion();

            primaryStage.setTitle("Gestion de la Paie du Personnel");
            primaryStage.setWidth(1200);
            primaryStage.setHeight(700);

            // Création de l'interface
            BorderPane root = new BorderPane();

            // Barre supérieure
            root.setTop(createTopBar());

            // Onglets
            tabPane = createTabs();
            root.setCenter(tabPane);

            // Barre inférieure
            root.setBottom(createStatusBar());

            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.show();

            updateStatus("Application démarrée - Connexion BD: "
                    + (bd.isConnected() ? "OK" : "ERREUR"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white;");

        Label titleLabel = new Label("SYSTÈME DE GESTION DE PAIE");
        titleLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button exitBtn = new Button("Quitter");
        exitBtn.setOnAction(e -> {
            bd.disconnect();
            System.exit(0);
        });

        topBar.getChildren().addAll(titleLabel, spacer, exitBtn);
        return topBar;
    }

    private TabPane createTabs() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().addAll(
                createPersonnelTab(),
                createSalaireTab(),
                createPrimeTab(),
                createCongeTab(),
                createRapportTab()
        );

        return tabs;
    }

    private Tab createPersonnelTab() {
        Tab tab = new Tab("Gestion Personnel", new PersonnelPane(bd, this));
        tab.setClosable(false);
        return tab;
    }

    private Tab createSalaireTab() {
        Tab tab = new Tab("Calcul Salaires", new SalairePane(bd, this));
        tab.setClosable(false);
        return tab;
    }

    private Tab createPrimeTab() {
        Tab tab = new Tab("Gestion Primes", new PrimePane(bd, this));
        tab.setClosable(false);
        return tab;
    }

    private Tab createCongeTab() {
        Tab tab = new Tab("Gestion Congés", new CongePane(bd, this));
        tab.setClosable(false);
        return tab;
    }

    private Tab createRapportTab() {
        Tab tab = new Tab("Bulletins de Paie", new BulletinPane(bd, this));
        tab.setClosable(false);
        return tab;
    }

    private HBox createStatusBar() {
        HBox statusBar = new HBox(10);
        statusBar.setPadding(new Insets(5));
        statusBar.setStyle("-fx-background-color: #ecf0f1;");

        Label label = new Label("Statut: ");
        statusLabel = new Label("Prêt");
        statusLabel.setStyle("-fx-font-weight: bold;");

        statusBar.getChildren().addAll(label, statusLabel);
        return statusBar;
    }

    public void updateStatus(String message) {
        statusLabel.setText(message);
    }

    public static void main(String[] args) {
        launch(args);
    }
}


                     
                
                
                
                
                