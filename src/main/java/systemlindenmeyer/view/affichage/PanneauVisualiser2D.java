package systemlindenmeyer.view.affichage;

import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * Panneau d'affichage en 2D.
 * Permet de dessiner un L-système et d'interagir avec (zoom, déplacement).
 */
public class PanneauVisualiser2D {

    private final Canvas canvas;
    private final StackPane container;
    private final Group groupe;

    private double zoom = 1.0;
    private double offsetX = 0;
    private double offsetY = 0;

    private double lastMouseX;
    private double lastMouseY;

    /**
     * Constructeur du panneau 2D.
     * Initialise le canvas et met en place les interactions (zoom et déplacement).
     */
    public PanneauVisualiser2D() {

        canvas = new Canvas(400, 400);
        groupe = new Group(canvas);
        container = new StackPane(groupe);
        container.getStyleClass().add("canvas-container");

        Rectangle clip = new Rectangle();
        container.setClip(clip);
        container.layoutBoundsProperty().addListener((obs, oldVal, bounds) -> {
            clip.setWidth(bounds.getWidth());
            clip.setHeight(bounds.getHeight());
        });

        DropShadow ombre = new DropShadow();
        ombre.setRadius(10);
        ombre.setOffsetX(3);
        ombre.setOffsetY(3);
        ombre.setColor(Color.rgb(0, 0, 0, 0.25));
        container.setEffect(ombre);

        container.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                canvas.widthProperty().bind(container.widthProperty().subtract(10));
                canvas.heightProperty().bind(container.heightProperty().subtract(10));
                remplirFondBlanc();
            }
        });

        /**
         * Gestion du zoom avec la molette de la souris
         */
        container.setOnScroll(e -> {

            double oldZoom = zoom;

            if (e.getDeltaY() > 0) zoom *= 1.1;
            else zoom /= 1.1;

            zoom = Math.max(0.2, Math.min(zoom, 5));

            double factor = zoom / oldZoom;

            offsetX = (offsetX - e.getX()) * factor + e.getX();
            offsetY = (offsetY - e.getY()) * factor + e.getY();

            appliquerTransformations();
        });

        /**
         * Début du déplacement avec clic gauche
         */
        container.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                lastMouseX = e.getSceneX();
                lastMouseY = e.getSceneY();
            }
        });

        /**
         * Déplacement du dessin en faisant glisser la souris
         */
        container.setOnMouseDragged(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {

                double dx = e.getSceneX() - lastMouseX;
                double dy = e.getSceneY() - lastMouseY;

                offsetX += dx;
                offsetY += dy;

                lastMouseX = e.getSceneX();
                lastMouseY = e.getSceneY();

                appliquerTransformations();
            }
        });
    }

    /**
     * Applique les transformations (zoom et déplacement) au groupe.
     */
    private void appliquerTransformations() {
        groupe.setScaleX(zoom);
        groupe.setScaleY(zoom);
        groupe.setTranslateX(offsetX);
        groupe.setTranslateY(offsetY);
    }

    /**
     * Réinitialise le zoom et la position.
     */
    public void resetZoom() {
        zoom = 1.0;
        offsetX = 0;
        offsetY = 0;
        appliquerTransformations();
    }

    /**
     * @return le canvas utilisé pour dessiner
     */
    public Canvas getCanvas() { return canvas; }

    /**
     * @return le conteneur principal du panneau
     */
    public StackPane getVue() { return container; }

    /**
     * Efface le dessin et remet le zoom à zéro.
     */
    public void effacer() {
        remplirFondBlanc();
        resetZoom();
    }

    /**
     * Remplit le canvas avec un fond blanc.
     */
    private void remplirFondBlanc() {
        var gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }
}