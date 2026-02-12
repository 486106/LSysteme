package systemlindenmeyer.model.symbole;

import systemlindenmeyer.view.tortue.Tortue;
import systemlindenmeyer.model.Contexte;
/**
 
 * Une interface pour représenter les symboles 
 * @author Amen ATTIOGBE, Université de Caen Normandie, France
 */

public interface Symbole 
{
    /**
	 * Pour pouvoir interpréter le mouvement de notre Tortue
	 */
    void interpreter(Tortue tortue);


    /**
     * Appliquer les règles de production du L-System.
     */
    Symbole developper(Contexte contexte);

    /**
	 * Retourne le texte comme un String
	 * 
	 * @return Un texte
	 */
    String toString();


    /**
	 * Retourne si notre règle est terminal ou pas
	 * 
	 * @return Vrai ou Faux
	 */
    boolean estTerminal();

}