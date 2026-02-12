package systemlindenmeyer.view.affichage;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import systemlindenmeyer.controller.ControleurPrincipal;

public class FenetrePrincipale extends Application {

    private final PanneauControle panneauControle = new PanneauControle();
    private final PanneauVisualiser panneauVisualiser = new PanneauVisualiser();

    @Override
    public void start(Stage stage) {
        // les exemples prédéfinis
        PanneauExemples panneauExemples = new PanneauExemples(exemple -> {
            panneauControle.getAxiom().setText(exemple.axiome);
            panneauControle.getAngle().setText(String.valueOf(exemple.angle));
            panneauControle.getIterations().getValueFactory().setValue(Integer.valueOf(exemple.iterations));
            panneauControle.getRegles().chargerRegles(exemple.regles);
        });
//Gestion du PanneauControle
        VBox controle = panneauControle.creerVue();
        ScrollPane scrollControle = new ScrollPane(controle);
        scrollControle.setMinWidth(300);
        scrollControle.setPrefWidth(320);
        scrollControle.setMaxWidth(340);
        scrollControle.setFitToWidth(true);
//Gestion du PanneauVisualiser
        StackPane visualiser = panneauVisualiser.getVue();
        HBox.setMargin(visualiser, new Insets(0, 15, 10, 0));
//PanneauControle + PanneauVisualiser allignés horizontalemen
        HBox bas = new HBox(20, scrollControle, visualiser);
        HBox.setHgrow(visualiser, Priority.ALWAYS);
        VBox.setVgrow(bas, Priority.ALWAYS);
// Alignement final de l'interface
        VBox root = new VBox(15, panneauExemples.getVue(), bas);
        root.setPadding(new Insets(10));
        root.getStyleClass().add("root-container");

        ControleurPrincipal controleur =
                new ControleurPrincipal(panneauVisualiser.getCanvas());

        panneauControle.getDessiner().setOnAction(e -> {
            try {
                controleur.dessiner(
                        panneauControle.getAxiom().getText(),
                        Double.parseDouble(panneauControle.getAngle().getText()),
                        panneauControle.getIterations().getValue(),
                        panneauControle.getRegles().getRegles()
                );
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });

        panneauControle.getEffacer().setOnAction(e -> {
            panneauVisualiser.effacer();
            panneauControle.reset();
        });

        Scene scene = new Scene(root, 1200, 700);
        scene.getStylesheets().add(
                FenetrePrincipale.class.getResource(
                        "/system/styles.css"
                ).toExternalForm()
        );

        stage.setScene(scene);
        stage.setTitle("Interpréteur du Système de Lindenmeyer");
        stage.setMaximized(true);
        stage.show();
        Platform.runLater(root::requestLayout);
    }

    public static void main(String[] args) {
        launch();
    }
}
