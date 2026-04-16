package systemlindenmeyer.view.affichage;

import javafx.scene.*;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;
import javafx.scene.PerspectiveCamera;

public class PanneauVisualiser3D {

    /**
     * les attributs
     */
    private final StackPane root;
    private final Group groupePlante;
    private final SubScene subScene;
    private final PerspectiveCamera camera;

    private double mouseRotateStartX, mouseRotateStartY;
    private double mouseDragStartX, mouseDragStartY;
    private  Boolean afficherFeuilles=true;
    private final PanneauControle panneauControle;
    private final Rotate rotateX;
    private final Rotate rotateY;

    private final PointLight sun;
    private final AmbientLight ambient;

    public PanneauVisualiser3D() {
        Group monde = new Group();
        groupePlante = new Group();
        panneauControle=new PanneauControle();
        // Fond neutre (gris clair ou blanc selon préférence, ici gris pour voir les volumes)
        subScene = new SubScene(monde, 800, 600, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.LIGHTGRAY);

        camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(10000);
        camera.setTranslateZ(-1500);
        subScene.setCamera(camera);

        /**
         * sol à la position 0
         */
        double niveauSol = 0;

        /**
         * Lumière Principale
         */
        sun = new PointLight(Color.WHITE);
        sun.setTranslateX(-500);
        sun.setTranslateY(-500);
        sun.setTranslateZ(-500);

        /**
         * lumière ambiante pour éviter les zones totalement noires
         */
        ambient = new AmbientLight(Color.rgb(150, 150, 150));

        monde.getChildren().addAll(sun, ambient, groupePlante);

        root = new StackPane(subScene);
        subScene.widthProperty().bind(root.widthProperty());
        subScene.heightProperty().bind(root.heightProperty());

        /**
         * Transformations pour la rotation à la souris
         */
        rotateX = new Rotate(0, 0, niveauSol, 0, Rotate.X_AXIS);
        rotateY = new Rotate(0, 0, niveauSol, 0, Rotate.Y_AXIS);
        groupePlante.getTransforms().addAll(rotateY, rotateX);

        activerSouris();
        activerZoom();
    }
    /**
     * Gestion des evenement au souris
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

    private void activerZoom() {
        root.setOnScroll(e -> {
            double delta = e.getDeltaY();
            double zoomSpeed = 2;
            double newZ = camera.getTranslateZ() + (delta * zoomSpeed);
            newZ = Math.max(-5000, Math.min(-100, newZ));
            camera.setTranslateZ(newZ);
        });
    }

    public Boolean getAfficherFeuilles() {
        return afficherFeuilles;
    }

    public Group getGroupe3D() { return groupePlante; }
    public StackPane getVue() { return root; }
    public void clear() { groupePlante.getChildren().clear(); }
}