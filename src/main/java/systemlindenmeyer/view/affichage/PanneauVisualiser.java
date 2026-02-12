package systemlindenmeyer.view.affichage;

import javafx.scene.canvas.Canvas;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

public class PanneauVisualiser {

    private final Canvas canvas;
    private final StackPane container;

    public PanneauVisualiser() {

        canvas = new Canvas(400, 400);
        container = new StackPane(canvas);
        container.getStyleClass().add("canvas-container");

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
    }


    public Canvas getCanvas() { return canvas; }
    public StackPane getVue() { return container; }

    public void effacer() { remplirFondBlanc(); }

    private void remplirFondBlanc() {
        var gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }
}
