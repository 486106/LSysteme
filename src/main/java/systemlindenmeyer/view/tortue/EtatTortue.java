package systemlindenmeyer.view.tortue;

public abstract class EtatTortue 
{
    private double x;
    private double y;
    private double direction;

    public EtatTortue(double x, double y)
    {
        this.x = x;
        this.y = y;
    }

    public double getX()
    {
        return this.x;
    }
    public double getY()
    {
        return this.y;
    }
    
}
