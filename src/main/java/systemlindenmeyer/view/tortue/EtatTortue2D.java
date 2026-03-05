package systemlindenmeyer.view.tortue;

public class EtatTortue2D extends EtatTortue {

    private double direction;

    public EtatTortue2D(double x, double y, double direction) {
        super(x, y);
        this.direction = direction;
    }

    public double getDirection() {
        return direction;
    }
}
