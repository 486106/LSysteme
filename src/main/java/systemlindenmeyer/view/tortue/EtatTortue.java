package systemlindenmeyer.view.tortue;

/**
 * Classe abstraite qui représente l'état de la tortue.
 * Elle stocke sa position (x, y) ainsi que sa direction.
 */
public abstract class EtatTortue
{
    private double x;
    private double y;
    private double direction;

    /**
     * Constructeur de la tortue.
     *
     * @param x position en x
     * @param y position en y
     */
    public EtatTortue(double x, double y)
    {
        this.x = x;
        this.y = y;
    }

    /**
     * @return la position en x
     */
    public double getX()
    {
        return this.x;
    }

    /**
     * @return la position en y
     */
    public double getY()
    {
        return this.y;
    }

}