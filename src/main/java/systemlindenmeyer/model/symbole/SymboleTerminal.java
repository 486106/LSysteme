package systemlindenmeyer.model.symbole;

import java.util.*;
import systemlindenmeyer.model.Contexte;
import systemlindenmeyer.view.tortue.Tortue;
import systemlindenmeyer.model.regle.Regle;

/**

 * Une classe pour :
 * Implémenter Symbole

 * Représenter les symboles finaux (F, +, -…)
 * @author Amen ATTIOGBE, Université de Caen Normandie, France
 */


public class SymboleTerminal implements Symbole
{

    private char lettre;

    public SymboleTerminal(char lettre)
    {
        this.lettre = lettre;
    }


    public char getLettre()
    {
        return this.lettre;
    }
    /**
     * Pour pouvoir interpréter le mouvement de notre Tortue
     * Soit il avance F
     * Soit il tourne à gauche -
     * Soit il tourne à droite +
     * On sauvegarde l'état de la tortue [
     * On restaure l'état de la tortue ]
     * @param  tortue graphique
     */
    public void interpreter(Tortue tortue)
    {
        switch (lettre)
        {

            case 'F':
                tortue.avancer();
                break;
            case 'f':
                tortue.avancerSansTracer();
                break;

            case '+':
                tortue.tournerDroite();
                break;

            case '-':
                tortue.tournerGauche();
                break;
            //pitch vers le bas
            case '&':
                tortue.descendre();
                break;
            //pitch vers le haut
            case '^':
                tortue.monter();
                break;
            case '\\':
                tortue.roulerGauche();
                break;
            //pitch vers le haut
            case '/':
                tortue.roulerDroite();
                break;
            case '|':
                tortue.demiTour();
                break;
            case '[':
                tortue.sauvegarderEtat();
                break;

            case ']':
                tortue.restaurerEtat();
                break;


            default:
                /*if (lettre >= 'A' && lettre <= 'Z') {
                    tortue.avancer();
                }*/
                break;
        }
    }

    /**
     * Pour pouvoir applique les règles du L-System pour produire une nouvelle séquence de symboles.
     * Si le symbole est terminal on le retourne
     * Sinon on cherche la règle du contexte
     * Si cette règle n'est pas nulle, on retourne la séquence produite par la règle
     * Sinon on retourne le symbole lui-meme
     * @param  contexte
     * @return Une sequence
     */
    @Override
    public Symbole developper(Contexte contexte) {
        // Cherche si on a une règle pour cette lettre
        List<Regle> regles = contexte.obtenirRegle(lettre);

        if (regles != null && !regles.isEmpty()) {
            // Parcourt les règles pour trouver celle qui correspond
            for (Regle regle : regles) {
                if (regle.correspond(this, contexte)) {
                    // Applique la première règle qui correspond
                    return regle.appliquer(this, contexte);
                }
            }
        }

        // Pas de règle, retourne le symbole tel quel
        return this;
    }


    @Override
    public boolean estTerminal() {
        return true;
    }

    @Override
    public String toString() {
        return String.valueOf(lettre);
    }


}