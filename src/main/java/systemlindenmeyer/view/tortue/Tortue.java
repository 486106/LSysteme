package systemlindenmeyer.view.tortue;

public interface Tortue {

    // Mouvement
    void avancer();
    void avancerSansTracer();
    void tournerDroite();
    void tournerGauche();

    // Gestion de pile
    void sauvegarderEtat();
    void restaurerEtat();

    // Paramètres
    void setAngleRotation(double angle);
    void setLongueurPas(double longueur);
     void monter();
    void descendre();
    // Réinitialisation
    void reset();
}
