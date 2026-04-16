package systemlindenmeyer.view.tortue;
/**
 * representation de l'état 3D de la tortue avec ses coordonnées et vecteurs
 */

public class EtatTortue3D extends EtatTortue{

    private final double z;

    private final double[] H;
    private final double[] L;
    private final double[] U;

    private final int profondeur;

    public EtatTortue3D(double x, double y, double z,
                        double[] H, double[] L, double[] U,
                        int profondeur) {

        super(x, y);
        this.z = z;
/**
 * copie des vecteurs pour eviter une mdification
 */
        this.H = H.clone();
        this.L = L.clone();
        this.U = U.clone();

        this.profondeur = profondeur;
    }

    public double getX() { return super.getX(); }

    public double getY() { return super.getY(); }

    public double getZ() { return z; }

    public double[] getH() { return H.clone(); }

    public double[] getL() { return L.clone(); }

    public double[] getU() { return U.clone(); }

    public int getProfondeur() { return profondeur; }
}