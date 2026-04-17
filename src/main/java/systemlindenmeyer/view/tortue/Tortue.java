package systemlindenmeyer.view.tortue;

/**
 * Interface représentant une tortue.
 * Elle définit les différentes actions possibles (mouvement, rotation, etc.).
 */
public interface Tortue {

    /**
     * Fait avancer la tortue en traçant.
     */
    void avancer();

    /**
     * Fait avancer la tortue sans tracer.
     */
    void avancerSansTracer();

    /**
     * Tourne la tortue vers la droite.
     */
    void tournerDroite();

    /**
     * Tourne la tortue vers la gauche.
     */
    void tournerGauche();

    /**
     * Effectue une rotation autour de l'axe longitudinal vers la droite.
     */
    void roulerDroite();

    /**
     * Effectue une rotation autour de l'axe longitudinal vers la gauche.
     */
    void roulerGauche();

    /**
     * Fait monter la tortue.
     */
    void monter();

    /**
     * Fait descendre la tortue.
     */
    void descendre();

    /**
     * Effectue un demi-tour.
     */
    void demiTour();

    /**
     * Sauvegarde l'état actuel de la tortue (position, direction, etc.).
     */
    void sauvegarderEtat();

    /**
     * Restaure le dernier état sauvegardé.
     */
    void restaurerEtat();

    /**
     * Définit l'angle de rotation utilisé par la tortue.
     *
     * @param angle angle de rotation
     */
    void setAngleRotation(double angle);

    /**
     * Définit la longueur d'un déplacement.
     *
     * @param longueur longueur du pas
     */
    void setLongueurPas(double longueur);

    /**
     * Réinitialise la tortue à son état initial.
     */
    void reset();
}