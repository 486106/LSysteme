package systemlindenmeyer.view.tortue;

/**
 * Représente l'état d'une tortue en 3D.
 * On stocke sa position (x, y, z), ses vecteurs d'orientation
 * ainsi que sa profondeur.
 */
public class EtatTortue3D extends EtatTortue{

    private final double z;

    private final double[] H;
    private final double[] L;
    private final double[] U;

    private final int profondeur;

    /**
     * Constructeur de la tortue 3D.
     *
     * @param x position en x
     * @param y position en y
     * @param z position en z
     * @param H vecteur heading (direction principale)
     * @param L vecteur left (gauche)
     * @param U vecteur up (haut)
     * @param profondeur niveau de profondeur (utile pour certaines structures)
     */
    public EtatTortue3D(double x, double y, double z,
                        double[] H, double[] L, double[] U,
                        int profondeur) {

        super(x, y);
        this.z = z;

        /**
         * Copie des vecteurs pour éviter qu'ils soient modifiés à l'extérieur
         */
        this.H = H.clone();
        this.L = L.clone();
        this.U = U.clone();

        this.profondeur = profondeur;
    }

    /**
     * @return position en x
     */
    public double getX() { return super.getX(); }

    /**
     * @return position en y
     */
    public double getY() { return super.getY(); }

    /**
     * @return position en z
     */
    public double getZ() { return z; }

    /**
     * @return copie du vecteur H
     */
    public double[] getH() { return H.clone(); }

    /**
     * @return copie du vecteur L
     */
    public double[] getL() { return L.clone(); }

    /**
     * @return copie du vecteur U
     */
    public double[] getU() { return U.clone(); }

    /**
     * @return la profondeur actuelle
     */
    public int getProfondeur() { return profondeur; }
}