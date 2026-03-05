package systemlindenmeyer.view.tortue;

public class EtatTortue3D extends EtatTortue {

    private double z;
    private double yaw;
    private double pitch;
    private int profondeur;

    public EtatTortue3D(double x, double y, double z,
                        double yaw, double pitch,
                        int profondeur) {

        super(x, y);
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.profondeur = profondeur;
    }

    public double getZ() { return z; }
    public double getYaw() { return yaw; }
    public double getPitch() { return pitch; }
    public int getProfondeur() { return profondeur; }
}