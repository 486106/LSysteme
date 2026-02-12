package systemlindenmeyer.view.tortue;

public class EtatTortue 
{
    private double x;
    private double y;
    private double direction;

    public EtatTortue(double x, double y, double direction)
    {
        this.x = x;
        this.y = y;
        this.direction = direction;
    }

    public double getX()
    {
        return this.x;
    }
    public double getY()
    {
        return this.y;
    }
    public double getDirection()
    {
        return this.direction;
    }
}
