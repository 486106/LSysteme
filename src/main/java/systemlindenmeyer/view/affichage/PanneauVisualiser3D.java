package systemlindenmeyer.view.affichage;

import javafx.scene.*;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;
import javafx.scene.PerspectiveCamera;

/**
 * Panneau d'affichage en 3D.
 * Permet de visualiser le L-système avec rotation, déplacement et zoom.
 */
public class PanneauVisualiser3D {

    /**
     * Les éléments principaux de la scène 3D
     */
    private final StackPane root;
    private final Group groupePlante;
    private final SubScene subScene;
    private final PerspectiveCamera camera;

    private double mouseRotateStartX, mouseRotateStartY;
    private double mouseDragStartX, mouseDragStartY;

    private Boolean afficherFeuilles = true;

    private final Rotate rotateX;
    private final Rotate rotateY;

    private final PointLight sun;
    private final AmbientLight ambient;

    /**
     * Constructeur du panneau 3D.
     * Initialise la scène, la caméra, les lumières et les interactions.
     */
    public PanneauVisualiser3D() {
        Group monde = new Group();
        groupePlante = new Group();

        /**
         * Création de la scène 3D avec un fond gris
         */
        subScene = new SubScene(monde, 800, 600, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.LIGHTGRAY);

        /**
         * Configuration de la caméra
         */
        camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(10000);
        camera.setTranslateZ(-1500);
        subScene.setCamera(camera);

        /**
         * Position du sol (origine)
         */
        double niveauSol = 0;

        /**
         * Lumière principale
         */
        sun = new PointLight(Color.WHITE);
        sun.setTranslateX(-500);
        sun.setTranslateY(-500);
        sun.setTranslateZ(-500);

        /**
         * Lumière ambiante pour éviter les zones trop sombres
         */
        ambient = new AmbientLight(Color.rgb(150, 150, 150));

        monde.getChildren().addAll(sun, ambient, groupePlante);

        root = new StackPane(subScene);
        subScene.widthProperty().bind(root.widthProperty());
        subScene.heightProperty().bind(root.heightProperty());

        /**
         * Rotation du modèle avec la souris
         */
        rotateX = new Rotate(0, 0, niveauSol, 0, Rotate.X_AXIS);
        rotateY = new Rotate(0, 0, niveauSol, 0, Rotate.Y_AXIS);
        groupePlante.getTransforms().addAll(rotateY, rotateX);

        activerSouris();
        activerZoom();
    }

    /**
     * Gère les interactions avec la souris :
     * - clic gauche : rotation
     * - clic droit : déplacement
     */
    private void activerSouris() {
        root.setOnMousePressed(e -> {
            if (e.isPrimaryButtonDown()) {
                mouseRotateStartX = e.getSceneX();
                mouseRotateStartY = e.getSceneY();
            }
            if (e.isSecondaryButtonDown()) {
                mouseDragStartX = e.getSceneX();
                mouseDragStartY = e.getSceneY();
            }
        });

        root.setOnMouseDragged(e -> {
            if (e.isPrimaryButtonDown()) {
                double deltaX = e.getSceneX() - mouseRotateStartX;
                double deltaY = e.getSceneY() - mouseRotateStartY;

                rotateY.setAngle(rotateY.getAngle() + deltaX * 0.3);
                rotateX.setAngle(rotateX.getAngle() - deltaY * 0.3);

                mouseRotateStartX = e.getSceneX();
                mouseRotateStartY = e.getSceneY();
            }

            if (e.isSecondaryButtonDown()) {
                double deltaX = e.getSceneX() - mouseDragStartX;
                double deltaY = e.getSceneY() - mouseDragStartY;

                groupePlante.setTranslateX(groupePlante.getTranslateX() + deltaX);
                groupePlante.setTranslateY(groupePlante.getTranslateY() + deltaY);

                mouseDragStartX = e.getSceneX();
                mouseDragStartY = e.getSceneY();
            }
        });
    }

    /**
     * Gère le zoom avec la molette de la souris.
     */
    private void activerZoom() {
        root.setOnScroll(e -> {
            double delta = e.getDeltaY();
            double zoomSpeed = 2;
            double newZ = camera.getTranslateZ() + (delta * zoomSpeed);

            newZ = Math.max(-5000, Math.min(-100, newZ));
            camera.setTranslateZ(newZ);
        });
    }

    /**
     * Indique si les feuilles doivent être affichées.
     *
     * @return true si les feuilles sont visibles
     */
    public Boolean getAfficherFeuilles() {
        return afficherFeuilles;
    }

    /**
     * @return le groupe contenant les objets 3D
     */
    public Group getGroupe3D() {
        return groupePlante;
    }

    /**
     * @return la vue principale du panneau
     */
    public StackPane getVue() {
        return root;
    }

    /**
     * Supprime tous les éléments affichés.
     */
    public void clear() {
        groupePlante.getChildren().clear();
    }
}