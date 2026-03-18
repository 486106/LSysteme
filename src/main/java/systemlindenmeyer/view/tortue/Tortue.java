package systemlindenmeyer.view.tortue;

public interface Tortue {

    // Mouvement
    void avancer();
    void avancerSansTracer();
    void tournerDroite();
    void tournerGauche();
    void roulerDroite();
    void roulerGauche();
    void monter();
    void descendre();
    void demiTour();
    // Gestion de pile
    void sauvegarderEtat();
    void restaurerEtat();
    // Paramètres
    void setAngleRotation(double angle);
    void setLongueurPas(double longueur);

    // Réinitialisation
    void reset();
}
