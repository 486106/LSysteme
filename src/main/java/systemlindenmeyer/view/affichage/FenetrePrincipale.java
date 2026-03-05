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
    private final PanneauVisualiser2D panneauVisualiser2D = new PanneauVisualiser2D();
    private final PanneauVisualiser3D panneauVisualiser3D = new PanneauVisualiser3D();

    @Override
    public void start(Stage stage) {

        PanneauExemples panneauExemples = new PanneauExemples(exemple -> {
            panneauControle.getAxiom().setText(exemple.axiome);
            panneauControle.getAngle().setText(String.valueOf(exemple.angle));
            panneauControle.getIterations().getValueFactory().setValue(exemple.iterations);
            panneauControle.getRegles().chargerRegles(exemple.regles);
        });

        VBox controle = panneauControle.creerVue();
        ScrollPane scrollControle = new ScrollPane(controle);
        scrollControle.setMinWidth(310);
        scrollControle.setPrefWidth(330);
        scrollControle.setMaxWidth(340);
        scrollControle.setFitToWidth(true);

        StackPane zoneAffichage = new StackPane(
                panneauVisualiser2D.getVue(),
                panneauVisualiser3D.getVue()
        );

        panneauVisualiser3D.getVue().setVisible(false);

        HBox.setMargin(zoneAffichage, new Insets(0, 15, 10, 0));

        HBox bas = new HBox(20, scrollControle, zoneAffichage);
        HBox.setHgrow(zoneAffichage, Priority.ALWAYS);
        VBox.setVgrow(bas, Priority.ALWAYS);

        VBox root = new VBox(15, panneauExemples.getVue(), bas);
        root.setPadding(new Insets(10));
        root.getStyleClass().add("root-container");

        ControleurPrincipal controleur =
                new ControleurPrincipal(
                        panneauVisualiser2D.getCanvas(),
                        panneauVisualiser3D
                );

        panneauControle.getDessiner().setOnAction(e -> {
            try {

                boolean mode3D = panneauControle.getChoix3D().isSelected();

                panneauVisualiser2D.getVue().setVisible(!mode3D);
                panneauVisualiser3D.getVue().setVisible(mode3D);

                if (!mode3D) {
                    panneauVisualiser2D.resetZoom();
                }

                panneauVisualiser3D.setModeNuit(panneauControle.isModeNuit());

                controleur.dessiner(
                        panneauControle.getAxiom().getText(),
                        Double.parseDouble(panneauControle.getAngle().getText()),
                        panneauControle.getIterations().getValue(),
                        panneauControle.getRegles().getRegles(),
                        mode3D
                );

            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });
        panneauControle.getEffacer().setOnAction(e -> {
            panneauVisualiser2D.effacer();
            panneauVisualiser3D.clear();
            panneauControle.reset();
        });

        panneauControle.getResetZoom().setOnAction(e ->
                panneauVisualiser2D.resetZoom()
        );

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