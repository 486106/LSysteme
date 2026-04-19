package systemlindenmeyer.view.affichage;

import java.io.File;
import java.util.*;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import systemlindenmeyer.controller.ControleurPrincipal;
import systemlindenmeyer.model.AnalyseurLSysteme;
import systemlindenmeyer.model.LSysteme;
import systemlindenmeyer.model.regle.Regle;
import systemlindenmeyer.model.regle.RegleSimple;
import systemlindenmeyer.model.regle.RegleStochastique;

/**
 * Classe principale de l'application.
 * Elle sert à afficher l'interface graphique et à gérer les actions de l'utilisateur
 * (dessin, effacement, chargement de fichier, etc.).
 */
public class FenetrePrincipale extends Application {

    private final PanneauControle panneauControle = new PanneauControle();
    private final PanneauVisualiser2D panneauVisualiser2D = new PanneauVisualiser2D();
    private final PanneauVisualiser3D panneauVisualiser3D = new PanneauVisualiser3D();

    /**
     * Méthode appelée au démarrage de l'application JavaFX.
     * Elle initialise toute l'interface et les événements.
     *
     * @param stage la fenêtre principale
     */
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
                        panneauVisualiser3D, panneauControle
                );

        /**
         * Bouton "Dessiner".
         * Lance le dessin du L-système avec les valeurs saisies.
         */
        panneauControle.getDessiner().setOnAction(e -> {
            try {

                boolean mode3D = panneauControle.getChoix3D().isSelected();
                boolean modeSec = panneauControle.getModeSec().isSelected();

                panneauVisualiser2D.getVue().setVisible(!mode3D);
                panneauVisualiser3D.getVue().setVisible(mode3D);

                if (!mode3D) {
                    panneauVisualiser2D.resetZoom();
                }

                controleur.dessiner(
                        panneauControle.getAxiom().getText(),
                        Double.parseDouble(panneauControle.getAngle().getText()),
                        panneauControle.getIterations().getValue(),
                        panneauControle.getRegles().getRegles(),
                        mode3D, modeSec
                );

            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });

        /**
         * Bouton "Effacer".
         * Permet de vider l'affichage et de remettre les champs à zéro.
         */
        panneauControle.getEffacer().setOnAction(e -> {
            panneauVisualiser2D.effacer();
            panneauVisualiser3D.clear();
            panneauControle.reset();
        });

        /**
         * Bouton pour réinitialiser le zoom en 2D.
         */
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

        /**
         * Bouton pour charger un fichier contenant un L-système.
         * Met à jour l'interface puis lance automatiquement le dessin.
         */
        panneauControle.getChargerFichier().setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Charger un L-système");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Fichiers L-System", "*.lsys", "*.txt")
            );

            File fichier = fileChooser.showOpenDialog(stage);
            if (fichier != null) {
                try {
                    /**
                     * Analyse du fichier pour récupérer le L-système
                     */
                    AnalyseurLSysteme analyseur = new AnalyseurLSysteme();
                    LSysteme systeme = analyseur.analyserFichier(fichier.getAbsolutePath());

                    /**
                     * Mise à jour de l'interface avec les données récupérées
                     */
                    mettreAJourInterfaceDepuisSysteme(systeme);

                    /**
                     * Affichage du nom du fichier chargé
                     */
                    panneauControle.getFichierCharge().setText("✓ " + fichier.getName());
                    panneauControle.getFichierCharge().setStyle("-fx-text-fill: green;");

                    /**
                     * Lancement automatique du dessin
                     */
                    boolean mode3D = panneauControle.getChoix3D().isSelected();
                    boolean modeSec = panneauControle.getModeSec().isSelected();
                    controleur.dessiner(
                            panneauControle.getAxiom().getText(),
                            Double.parseDouble(panneauControle.getAngle().getText()),
                            panneauControle.getIterations().getValue(),
                            panneauControle.getRegles().getRegles(),
                            mode3D, modeSec
                    );

                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR,
                            "Erreur lors du chargement : " + ex.getMessage()).showAndWait();
                    panneauControle.getFichierCharge().setText("✗ Erreur de chargement");
                    panneauControle.getFichierCharge().setStyle("-fx-text-fill: red;");
                }
            }
        });
    }

    /**
     * Met à jour les champs de l'interface à partir d'un L-système chargé.
     *
     * @param systeme le L-système récupéré depuis le fichier
     */
    private void mettreAJourInterfaceDepuisSysteme(LSysteme systeme) {

        panneauControle.getAxiom().setText(systeme.getAxiom().toString());

        panneauControle.getAngle().setText(String.valueOf(systeme.getAngle()));

        panneauControle.getIterations().getValueFactory().setValue(4);

        /**
         * Transformation des règles pour les afficher dans l'interface
         */
        List<String[]> reglesPourUI = new ArrayList<>();
        Map<Character, List<Regle>> reglesMap = systeme.getRegles();

        for (List<Regle> liste : reglesMap.values()) {
            for (Regle r : liste) {
                if (r instanceof RegleSimple) {
                    reglesPourUI.add(new String[]{r.getPredecesseur() + ":" + r.getSuccesseur(), "100"});
                } else if (r instanceof RegleStochastique rs) {
                    for (var opt : rs.getOptions()) {
                        reglesPourUI.add(new String[]{
                                rs.getPredecesseur() + ":" + opt.getProduction().toString(),
                                String.valueOf(opt.getProbabilite() * 100)
                        });
                    }
                }
            }
        }

        panneauControle.getRegles().chargerReglesV2(reglesPourUI);
    }

    /**
     * Point d'entrée de l'application.
     *
     * @param args arguments de la ligne de commande
     */
    public static void main(String[] args) {
        launch();
    }
}