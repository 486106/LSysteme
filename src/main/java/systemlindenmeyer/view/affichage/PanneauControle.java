package systemlindenmeyer.view.affichage;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class PanneauControle {

    private final TextField axiom;
    private final TextField angle;
    private final Spinner<Integer> iterations;
    private final PanneauRegles panneauRegles;
    private final Button dessiner, effacer;
///pour le parser
    private final Button chargerFichier;
    private final Label fichierCharge;

    public PanneauControle() {

        axiom = new TextField();
        axiom.setPromptText("Axiome");

        angle = new TextField();
        angle.setPromptText("Angle");

        iterations = new Spinner<>(0, 12, 5);
        iterations.setEditable(true);

        panneauRegles = new PanneauRegles();

        dessiner = new Button("Dessiner");
        effacer = new Button("Effacer");

        dessiner.setId("btnDessiner");
        effacer.setId("btnEffacer");

        dessiner.setPrefSize(180, 38);
        effacer.setPrefSize(180, 38);


        chargerFichier = new Button("Charger fichier .lsys");
        fichierCharge = new Label("Aucun fichier chargé");
        fichierCharge.setStyle("-fx-text-fill: gray;");
        
        chargerFichier.setPrefSize(180, 38);
        chargerFichier.setId("btnCharger");
    }

    private Label titre(String t) {
        Label l = new Label(t);
        l.getStyleClass().add("section-title");
        return l;
    }

    public VBox creerVue() {
        VBox root = new VBox(15,
                titre("Axiome"), axiom,
                titre("Angle"), angle,
                titre("Itérations"), iterations,
                titre("Règles"), panneauRegles.getVue(),chargerFichier,fichierCharge,   
                new VBox(10, dessiner, effacer)
        );
        root.setPadding(new Insets(15));
        root.getStyleClass().add("control-panel");
        return root;
    }

    public TextField getAxiom() { return axiom; }
    public TextField getAngle() { return angle; }
    public Spinner<Integer> getIterations() { return iterations; }
    public PanneauRegles getRegles() { return panneauRegles; }
    public Button getDessiner() { return dessiner; }
    public Button getEffacer() { return effacer; }


    public Button getChargerFichier() { return chargerFichier; }
    public Label getFichierCharge() { return fichierCharge; }

    public void reset() {
        axiom.clear();
        angle.clear();
        iterations.getValueFactory().setValue(Integer.valueOf(4));
        panneauRegles.clearAll();
    }
}
