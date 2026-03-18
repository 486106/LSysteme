package systemlindenmeyer.view.affichage;

import javafx.scene.*;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.Sphere;
import javafx.scene.shape.CullFace;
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

    // NOUVEAUX ÉLÉMENTS
    private final Sphere ciel;
    private final Sphere lune;

    public PanneauVisualiser3D() {

        Group monde = new Group();
        groupePlante = new Group();

        subScene = new SubScene(monde, 800, 600, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.web("#B3E5FC"));

        camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(10000);
        camera.setTranslateZ(-1500);
        subScene.setCamera(camera);

        // ================= SOL =================
        Box sol = new Box(3000, 5, 3000);
        double niveauSol = 150;
        sol.setTranslateY(niveauSol);

        PhongMaterial sol_Mat = new PhongMaterial();
        try {
            Image textureSol = new Image(
                    getClass().getResource("/system/textures/grass1.jpg").toExternalForm()
            );
            sol_Mat.setDiffuseMap(textureSol);
        } catch (Exception e) {
            sol_Mat.setDiffuseColor(Color.SADDLEBROWN);
        }
        sol.setMaterial(sol_Mat);

        // ================= CIEL (SPHÈRE GÉANTE) =================
        ciel = new Sphere(5000);
        ciel.setCullFace(CullFace.FRONT); // voir intérieur

        PhongMaterial cielMat = new PhongMaterial();
        try {
            Image textureCiel = new Image(
                    getClass().getResource("/system/textures/sky_night.jpg").toExternalForm()
            );
            cielMat.setDiffuseMap(textureCiel);
        } catch (Exception e) {
            cielMat.setDiffuseColor(Color.web("#0B0F2A"));
        }
        ciel.setMaterial(cielMat);

        // ================= LUNE =================
        lune = new Sphere(120);

        PhongMaterial luneMat = new PhongMaterial();
        try {
            Image textureLune = new Image(
                    getClass().getResource("/system/textures/moonn.jpg").toExternalForm()
            );
            luneMat.setDiffuseMap(textureLune);
        } catch (Exception e) {
            luneMat.setDiffuseColor(Color.LIGHTGRAY);
        }
        lune.setMaterial(luneMat);

        lune.setTranslateX(-900);
        lune.setTranslateY(-550);
        lune.setTranslateZ(1800);

        lune.setVisible(false); // visible seulement en mode nuit

        // ================= LUMIÈRES =================
        sun = new PointLight(Color.WHITE);
        sun.setTranslateX(-380);
        sun.setTranslateY(-580);
        sun.setTranslateZ(-380);

        ambient = new AmbientLight(Color.rgb(100,100,100));

        monde.getChildren().addAll(ciel, sol, lune, sun, ambient, groupePlante);

        root = new StackPane(subScene);
        subScene.widthProperty().bind(root.widthProperty());
        subScene.heightProperty().bind(root.heightProperty());

        rotateX = new Rotate(0, 0, niveauSol, 0, Rotate.X_AXIS);
        rotateY = new Rotate(0, 0, niveauSol, 0, Rotate.Y_AXIS);

        groupePlante.getTransforms().addAll(rotateY, rotateX);

        activerSouris();
        activerZoom();
    }

    // ================= MODE JOUR / NUIT =================
    public void setModeNuit(boolean nuit) {

        if (!nuit) {
            // JOUR
            subScene.setFill(Color.web("#B3E5FC"));
            ambient.setColor(Color.rgb(100,100,100));
            sun.setColor(Color.WHITE);
            lune.setVisible(false);
            ciel.setVisible(false);

        } else {
            // NUIT
            subScene.setFill(Color.BLACK);

            // plus de lumière pour voir la plante
            ambient.setColor(Color.rgb(40,70,40));

            // lumière un peu verte
            sun.setColor(Color.web("#9FD4B0"));

            lune.setVisible(true);
            ciel.setVisible(true);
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
                double newAngleX = rotateX.getAngle() - deltaY * 0.3;

                double maxAngle = 65;
                double minAngle = -70;

                newAngleX = Math.max(minAngle, Math.min(maxAngle, newAngleX));
                rotateX.setAngle(newAngleX);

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

            double newZ = camera.getTranslateZ() + (-delta * zoomSpeed);
            newZ = Math.max(-3000, Math.min(-200, newZ));

            camera.setTranslateZ(newZ);
        });
    }

    public Group getGroupe3D() {
        return groupePlante;
    }

    public StackPane getVue() {
        return root;
    }

    public void clear() {
        groupePlante.getChildren().clear();
    }
}