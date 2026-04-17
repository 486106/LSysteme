package systemlindenmeyer.view.tortue;

/**
 * Représentation de l'état de la tortue en 2D.
 * En plus de la position (x, y), on stocke aussi la direction.
 */
public class EtatTortue2D extends EtatTortue {

    private double direction;

    /**
     * Constructeur de la tortue 2D.
     *
     * @param x position en x
     * @param y position en y
     * @param direction direction de la tortue (angle)
     */
    public EtatTortue2D(double x, double y, double direction) {
        super(x, y);
        this.direction = direction;
    }

    /**
     * @return la direction de la tortue
     */
    public double getDirection() {
        return direction;
    }
}