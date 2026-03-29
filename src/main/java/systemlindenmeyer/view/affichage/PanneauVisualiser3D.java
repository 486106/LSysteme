package systemlindenmeyer.view.affichage;

import javafx.scene.*;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;
import javafx.scene.PerspectiveCamera;

public class PanneauVisualiser3D {

    private final StackPane root;
    private final Group groupePlante;
    private final SubScene subScene;
    private final PerspectiveCamera camera;

    private double mouseRotateStartX, mouseRotateStartY;
    private double mouseDragStartX, mouseDragStartY;

    private final Rotate rotateX;
    private final Rotate rotateY;

    private final PointLight sun;
    private final AmbientLight ambient;

    public PanneauVisualiser3D() {
        Group monde = new Group();
        groupePlante = new Group();

        // Fond neutre (gris clair ou blanc selon préférence, ici gris pour voir les volumes)
        subScene = new SubScene(monde, 800, 600, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.LIGHTGRAY);

        camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(10000);
        camera.setTranslateZ(-1500);
        subScene.setCamera(camera);

        // On définit le niveau zéro au centre
        double niveauSol = 0;

        // ================= LUMIÈRES =================
        // Une lumière directionnelle pour donner du relief aux branches
        sun = new PointLight(Color.WHITE);
        sun.setTranslateX(-500);
        sun.setTranslateY(-500);
        sun.setTranslateZ(-500);

        // Une lumière ambiante pour éviter les zones totalement noires
        ambient = new AmbientLight(Color.rgb(150, 150, 150));

        // On ajoute uniquement la plante et les lumières au monde
        monde.getChildren().addAll(sun, ambient, groupePlante);

        root = new StackPane(subScene);
        subScene.widthProperty().bind(root.widthProperty());
        subScene.heightProperty().bind(root.heightProperty());

        // Transformations pour la rotation à la souris
        rotateX = new Rotate(0, 0, niveauSol, 0, Rotate.X_AXIS);
        rotateY = new Rotate(0, 0, niveauSol, 0, Rotate.Y_AXIS);
        groupePlante.getTransforms().addAll(rotateY, rotateX);

        activerSouris();
        activerZoom();
    }

    // Gardé pour compatibilité avec ton controller, mais ne change que le fond
    public void setModeNuit(boolean nuit) {
        if (!nuit) {
            subScene.setFill(Color.LIGHTGRAY);
            ambient.setColor(Color.rgb(150, 150, 150));
        } else {
            subScene.setFill(Color.web("#1A1A1A")); // Gris très foncé
            ambient.setColor(Color.rgb(80, 80, 80));
        }
    }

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

    public Group getGroupe3D() { return groupePlante; }
    public StackPane getVue() { return root; }
    public void clear() { groupePlante.getChildren().clear(); }
}