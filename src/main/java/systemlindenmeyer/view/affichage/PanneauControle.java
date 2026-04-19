package systemlindenmeyer.view.affichage;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Classe qui représente le panneau de contrôle de l'application.
 * Elle contient tous les éléments permettant à l'utilisateur de saisir
 * les paramètres du L-système (axiome, angle, règles, etc.).
 */
public class PanneauControle {

    private final TextField axiom;
    private final TextField angle;
    private final Spinner<Integer> iterations;
    private final PanneauRegles panneauRegles;

    // pour le parser
    private final Button chargerFichier;
    private final Label fichierCharge;
    private final Button dessiner, effacer, resetZoom;
    private final RadioButton choix2D, choix3D, modeJour, modeSec;
    private final String fontStyle = "-fx-font-size: 12px; -fx-font-style: italic; -fx-font-weight: bold;";

    /**
     * Constructeur du panneau de contrôle.
     * Initialise tous les composants graphiques.
     */
    public PanneauControle() {

        /**
         * Initialisation des champs de saisie
         */
        axiom = new TextField();
        axiom.setPromptText("Axiome");

        angle = new TextField();
        angle.setPromptText("Angle");

        iterations = new Spinner<>(0, 12, 5);
        iterations.setEditable(true);

        /**
         * Choix du mode d'affichage (2D ou 3D)
         */
        ToggleGroup group = new ToggleGroup();
        choix2D = new RadioButton("2D");
        choix3D = new RadioButton("3D");
        choix2D.setToggleGroup(group);
        choix3D.setToggleGroup(group);
        choix2D.setSelected(true);

        /**
         * Choix du mode de couleur (jour ou sec)
         */
        modeJour = new RadioButton("Vert");
        modeSec = new RadioButton("Sec");
        ToggleGroup groupeModeLumiere = new ToggleGroup();
        modeJour.setToggleGroup(groupeModeLumiere);
        modeSec.setToggleGroup(groupeModeLumiere);
        modeJour.setSelected(true);

        /**
         * Panneau pour gérer les règles
         */
        panneauRegles = new PanneauRegles();

        /**
         * Boutons principaux
         */
        dessiner = new Button("Dessiner");
        effacer = new Button("Effacer");
        resetZoom = new Button("Reset zoom");

        resetZoom.setPrefSize(180, 38);
        dessiner.setId("btnDessiner");
        effacer.setId("btnEffacer");
        resetZoom.setId("btnReset");

        dessiner.setPrefSize(180, 38);
        effacer.setPrefSize(180, 38);

        /**
         * Bouton pour charger un fichier
         */
        chargerFichier = new Button("Charger fichier .lsys");
        fichierCharge = new Label("Aucun fichier chargé");
        fichierCharge.setStyle("-fx-text-fill: gray;");

        chargerFichier.setPrefSize(180, 38);
        chargerFichier.setId("btnCharger");
    }

    /**
     * Crée un titre de section dans le panneau.
     *
     * @param t le texte du titre
     * @return un label stylisé
     */
    private Label titre(String t) {
        Label l = new Label(t);
        l.getStyleClass().add("section-title");
        return l;
    }

    /**
     * Ligne permettant de choisir le mode de couleur.
     *
     * @return une HBox contenant les boutons radio
     */
    private HBox ligneLumiere() {
        Label lbl = new Label("Ambiance :");
        lbl.setStyle(fontStyle + "-fx-text-fill: #333;");
        return new HBox(10, lbl, modeJour, modeSec);
    }

    /**
     * Ligne permettant de choisir le mode d'affichage (2D ou 3D).
     *
     * @return une HBox contenant les boutons radio
     */
    private HBox ligneMode() {
        Label lbl = new Label("Affichage :");
        lbl.setStyle(fontStyle + "-fx-text-fill: #333;");
        return new HBox(10, lbl, choix2D, choix3D);
    }

    /**
     * Crée la vue principale du panneau de contrôle.
     *
     * @return un VBox contenant tous les éléments de l'interface
     */
    public VBox creerVue() {
        VBox root = new VBox(15,
                titre("Axiome"), axiom,
                titre("Angle"), angle,
                titre("Itérations"), iterations,
                titre("Règles"), panneauRegles.getVue(), chargerFichier, fichierCharge,
                new VBox(10, dessiner, effacer),
                ligneMode(),
                ligneLumiere(),
                new VBox(10, dessiner, effacer, resetZoom)
        );
        root.setPadding(new Insets(15));
        root.getStyleClass().add("control-panel");
        return root;
    }

    /**
     * Retourne le bouton radio pour le mode jour.
     */
    public RadioButton getModeJour() {
        return modeJour;
    }

    /**
     * Retourne le bouton radio pour le mode sec.
     */
    public RadioButton getModeSec() {
        return modeSec;
    }

    /**
     * @return le champ de l'axiome
     */
    public TextField getAxiom() { return axiom; }

    /**
     * @return le champ de l'angle
     */
    public TextField getAngle() { return angle; }

    /**
     * @return le spinner du nombre d'itérations
     */
    public Spinner<Integer> getIterations() { return iterations; }

    /**
     * @return le panneau des règles
     */
    public PanneauRegles getRegles() { return panneauRegles; }

    /**
     * @return le bouton dessiner
     */
    public Button getDessiner() { return dessiner; }

    /**
     * @return le bouton effacer
     */
    public Button getEffacer() { return effacer; }

    /**
     * @return le bouton pour charger un fichier
     */
    public Button getChargerFichier() { return chargerFichier; }

    /**
     * @return le label affichant le fichier chargé
     */
    public Label getFichierCharge() { return fichierCharge; }

    /**
     * @return le bouton de reset du zoom
     */
    public Button getResetZoom() { return resetZoom; }

    /**
     * @return le bouton radio 2D
     */
    public RadioButton getChoix2D() { return choix2D; }

    /**
     * @return le bouton radio 3D
     */
    public RadioButton getChoix3D() { return choix3D; }

    /**
     * Réinitialise les champs du panneau.
     */
    public void reset() {
        axiom.clear();
        angle.clear();
        iterations.getValueFactory().setValue(4);
        panneauRegles.clearAll();
    }
}