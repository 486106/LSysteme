package systemlindenmeyer.view.affichage;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class PanneauControle {

    private final TextField axiom;
    private final TextField angle;
    private final Spinner<Integer> iterations;
    private final PanneauRegles panneauRegles;

///pour le parser
    private final Button chargerFichier;
    private final Label fichierCharge;

    private final Button dessiner, effacer,resetZoom;
    private final RadioButton choix2D,choix3D,modeJour, modeNuit;
    private final String fontStyle = "-fx-font-size: 12px; -fx-font-style: italic; -fx-font-weight: bold;";
    public PanneauControle() {

        axiom = new TextField();
        axiom.setPromptText("Axiome");

        angle = new TextField();
        angle.setPromptText("Angle");

        iterations = new Spinner<>(0, 12, 5);
        iterations.setEditable(true);
        ToggleGroup group = new ToggleGroup();
        choix2D = new RadioButton("2D");
        choix3D = new RadioButton("3D");
        choix2D.setToggleGroup(group);
        choix3D.setToggleGroup(group);
        choix2D.setSelected(true);

        modeJour = new RadioButton("Jour");
        modeNuit = new RadioButton("Nuit");
        ToggleGroup groupeModeLumiere = new ToggleGroup();
        modeJour.setToggleGroup(groupeModeLumiere);
        modeNuit.setToggleGroup(groupeModeLumiere);

        modeJour.setSelected(true);
        panneauRegles = new PanneauRegles();
        dessiner = new Button("Dessiner");
        effacer = new Button("Effacer");
        resetZoom = new Button("Reset zoom");
        resetZoom.setPrefSize(180, 38);
        dessiner.setId("btnDessiner");
        effacer.setId("btnEffacer");
        resetZoom.setId("btnReset");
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
    private HBox ligneLumiere() {
        Label lbl = new Label("Ambiance :");
        lbl.setStyle(fontStyle + "-fx-text-fill: #333;");
        return new HBox(10, lbl, modeJour, modeNuit);
    }
    private HBox ligneMode() {
        Label lbl = new Label("Affichage :");
       lbl.setStyle(fontStyle + "-fx-text-fill: #333;");
        return new HBox(10, lbl, choix2D, choix3D);
    }
    public VBox creerVue() {
        VBox root = new VBox(15,
                titre("Axiome"), axiom,
                titre("Angle"), angle,
                titre("Itérations"), iterations,
                titre("Règles"), panneauRegles.getVue(),chargerFichier,fichierCharge,   
                new VBox(10, dessiner, effacer),
                ligneMode(),
                ligneLumiere(),
                new VBox(10, dessiner, effacer, resetZoom)

        );
        root.setPadding(new Insets(15));
        root.getStyleClass().add("control-panel");
        return root;
    }
    public boolean isModeNuit() {
        return modeNuit.isSelected();
    }
    public TextField getAxiom() { return axiom; }
    public TextField getAngle() { return angle; }
    public Spinner<Integer> getIterations() { return iterations; }
    public PanneauRegles getRegles() { return panneauRegles; }
    public Button getDessiner() { return dessiner; }
    public Button getEffacer() { return effacer; }


    public Button getChargerFichier() { return chargerFichier; }
    public Label getFichierCharge() { return fichierCharge; }

    public Button getResetZoom() { return resetZoom; }
    public RadioButton getChoix2D() { return choix2D; }
    public RadioButton getChoix3D() { return choix3D; }
    public void reset() {
        axiom.clear();
        angle.clear();
        iterations.getValueFactory().setValue(4);
        panneauRegles.clearAll();
    }
}
