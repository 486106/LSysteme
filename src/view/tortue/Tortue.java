package view.tortue;

/**
 * Interface pour une tortue graphique.
 */
public interface Tortue {
    
    // Mouvements de base
    void avancer();
    void tournerGauche();
    void tournerDroite();
    
    // Gestion de l'état (pour les branches)
    void sauvegarderEtat();
    void restaurerEtat();
    
    // Position
    double getX();
    double getY();
    double getDirection();
    
    // Configuration
    void setAngleRotation(double angle);
    void setLongueurPas(double longueur);
}
