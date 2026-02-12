package systemlindenmeyer.model.regle;

import systemlindenmeyer.model.Contexte;
import systemlindenmeyer.model.symbole.Symbole;
import systemlindenmeyer.model.symbole.SymboleTerminal;

/**
 * Règle simple (déterministe).
 * Remplace toujours un symbole par la même RegleTemporaireproduction.
 * Exemple: A → F[+A][-A]
 */
public class RegleSimple implements Regle {
    private char predecesseur;  // Symbole à remplacer (ex: 'A')
    private Symbole successeur; // Production de remplacement

    /** Constructeur - crée une règle simple */
    public RegleSimple(char predecesseur, Symbole successeur) {
        this.predecesseur = predecesseur;
        this.successeur = successeur;
    }

    /**
     * Vérifie si le symbole correspond au prédecesseur de la règle.
     * Ne vérifie que les symboles terminaux.
     */
    @Override
    public boolean correspond(Symbole symbole, Contexte contexte) {
        if (symbole instanceof SymboleTerminal) {
            // Compare la lettre du symbole terminal avec le prédecesseur
            return ((SymboleTerminal) symbole).getLettre() == predecesseur;
        }
        return false; // Les séquences ne sont pas traitées par les règles simples
    }

    /**
     * Applique la règle - retourne toujours la même production.
     * Note: on pourrait cloner la production pour éviter les effets de bord.
     */
    @Override
    public Symbole appliquer(Symbole symbole, Contexte contexte) {
        return successeur;
    }

    @Override
    public char getPredecesseur() {
        return predecesseur;
    }

    @Override
    public Symbole getSuccesseur() {
        return successeur;
    }

    /** Représentation textuelle de la règle */
    @Override
    public String toString() {
        return predecesseur + " → " + successeur.toString();
    }
}
