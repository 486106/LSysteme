package systemlindenmeyer.view.tortue;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.Stack;

/**
 * Implémentation d'une tortue en 2D.
 * Elle permet de dessiner sur un canvas en suivant les instructions
 * d'un L-système.
 */
public class Tortue2D implements Tortue {

    private double x, y;
    private double direction = -90;
    private double pas = 10;
    private double angleRotation = 25;

    private final GraphicsContext gc;
    private final Stack<EtatTortue2D> pile = new Stack<>();

    /**
     * Constructeur de la tortue 2D.
     *
     * @param gc contexte graphique utilisé pour dessiner
     * @param startX position initiale en x
     * @param startY position initiale en y
     */
    public Tortue2D(GraphicsContext gc, double startX, double startY) {
        this.gc = gc;
        this.x = startX;
        this.y = startY;
        gc.setStroke(Color.GREEN);
        gc.setLineWidth(1);
    }

    /**
     * Avance la tortue en traçant une ligne.
     */
    @Override
    public void avancer() {
        double direction = Math.toRadians(this.direction);
        double newX = x + pas * Math.cos(direction);
        double newY = y + pas * Math.sin(direction);
        gc.strokeLine(x, y, newX, newY);
        x = newX; y = newY;
    }

    /**
     * Avance la tortue sans tracer.
     */
    @Override
    public void avancerSansTracer(){
        double direction = Math.toRadians(this.direction);
        double newX = x + pas * Math.cos(direction);
        double newY = y + pas * Math.sin(direction);

        x = newX; y = newY;
    }

    /**
     * Non utilisé en 2D.
     */
    @Override
    public void monter() {}

    /**
     * Non utilisé en 2D.
     */
    @Override
    public void descendre() {}

    /**
     * Tourne la tortue vers la droite.
     */
    @Override public void tournerDroite() { direction += angleRotation; }

    /**
     * Tourne la tortue vers la gauche.
     */
    @Override public void tournerGauche() { direction -= angleRotation; }

    /**
     * Non utilisé en 2D.
     */
    @Override
    public void roulerDroite() {}

    /**
     * Non utilisé en 2D.
     */
    @Override
    public void roulerGauche() {}

    /**
     * Non utilisé ici.
     */
    @Override
    public void demiTour() {}

    /**
     * Sauvegarde l'état actuel de la tortue dans une pile.
     */
    @Override
    public void sauvegarderEtat() {
        pile.push(new EtatTortue2D(x, y, direction));
    }

    /**
     * Restaure le dernier état sauvegardé.
     */
    @Override
    public void restaurerEtat() {
        if (!pile.isEmpty()) {
            EtatTortue2D e = pile.pop();
            x = e.getX();
            y = e.getY();
            direction = e.getDirection();
        }
    }

    /**
     * Définit l'angle de rotation.
     *
     * @param a nouvel angle
     */
    @Override
    public void setAngleRotation(double a) { angleRotation = a; }

    /**
     * Définit la longueur du pas.
     *
     * @param l longueur du déplacement
     */
    @Override
    public void setLongueurPas(double l) { pas = l; }

    /**
     * Réinitialise la tortue.
     */
    @Override
    public void reset() { pile.clear(); }
}