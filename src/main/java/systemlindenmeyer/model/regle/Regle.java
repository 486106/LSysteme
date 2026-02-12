package systemlindenmeyer.model.regle;

import systemlindenmeyer.model.Contexte;
import systemlindenmeyer.model.symbole.Symbole;

/**
 * Interface représentant une règle de réécriture.
 * Définit comment transformer un symbole pendant le développement.
 * Pattern: Strategy - permet différentes implémentations de règles.
 */
public interface Regle {
    /**
     * Vérifie si la règle peut être appliquée à un symbole donné.
     * @param symbole Le symbole à tester
     * @param contexte Le contexte d'exécution
     * @return true si la règle s'applique
     */
    boolean correspond(Symbole symbole, Contexte contexte);
    
    /**
     * Applique la règle au symbole.
     * @param symbole Le symbole à transformer
     * @param contexte Le contexte d'exécution
     * @return Le symbole résultant
     */
    Symbole appliquer(Symbole symbole, Contexte contexte);
    
    /** Retourne le symbole que cette règle remplace (prédécesseur) */
    char getPredecesseur();
    
    /** Retourne la production de la règle (successeur) */
    Symbole getSuccesseur();
}
