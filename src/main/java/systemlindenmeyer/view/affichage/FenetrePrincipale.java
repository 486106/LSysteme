package systemlindenmeyer.view.affichage;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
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



        // Dans start(), après avoir créé le contrôleur
panneauControle.getChargerFichier().setOnAction(e -> {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Charger un L-système");
    fileChooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("Fichiers L-System", "*.lsys", "*.txt")
    );
    
    File fichier = fileChooser.showOpenDialog(stage);
    if (fichier != null) {
        try {
            // Utiliser ton analyseur existant
            AnalyseurLSysteme analyseur = new AnalyseurLSysteme();
            LSysteme systeme = analyseur.analyserFichier(fichier.getAbsolutePath());
            
            // Mettre à jour l'interface avec les données du fichier
            mettreAJourInterfaceDepuisSysteme(systeme);
            
            // Afficher le nom du fichier chargé
            panneauControle.getFichierCharge().setText("✓ " + fichier.getName());
            panneauControle.getFichierCharge().setStyle("-fx-text-fill: green;");
            
            // Dessiner automatiquement
            controleur.dessiner(
                panneauControle.getAxiom().getText(),
                Double.parseDouble(panneauControle.getAngle().getText()),
                panneauControle.getIterations().getValue(),
                panneauControle.getRegles().getRegles()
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
    private void mettreAJourInterfaceDepuisSysteme(LSysteme systeme) {
    // Axiome
    panneauControle.getAxiom().setText(systeme.getAxiom().toString());
    
    // Angle
    panneauControle.getAngle().setText(String.valueOf(systeme.getAngle()));
    
    // Itérations (valeur par défaut)
    panneauControle.getIterations().getValueFactory().setValue(4);
    
    // Règles
    List<String> reglesTexte = new ArrayList<>();
    Map<Character, List<Regle>> reglesMap = systeme.getRegles();
    
    for (Map.Entry<Character, List<Regle>> entry : reglesMap.entrySet()) {
        for (Regle r : entry.getValue()) {
            if (r instanceof RegleSimple) {
                reglesTexte.add(r.getPredecesseur() + " : " + r.getSuccesseur());
            } else if (r instanceof RegleStochastique) {
                // Format spécial pour stochastique
                RegleStochastique rs = (RegleStochastique) r;
                // TODO: extraire le format texte
            }
        }
    }
    
    panneauControle.getRegles().chargerRegles(reglesTexte);
}
    public static void main(String[] args) {
        launch();
    }
}
