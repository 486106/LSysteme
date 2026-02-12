package systemlindenmeyer.model.symbole;

import systemlindenmeyer.model.Contexte;
import systemlindenmeyer.view.tortue.Tortue;
import java.util.List;
import java.util.ArrayList;
/**

 * Une classe pour :
 * Implémenter Sequence

 * Représenter la liste des symboles de façon ordonné
 * Sequence implémente le pattern Composite et permet de réécrire et d’interpréter récursivement une suite de symboles
 * @author Amen ATTIOGBE, Université de Caen Normandie, France
 */

public class Sequence implements Symbole
{
    /**
	 * C’est la liste des symboles de la séquence
	 * L’ordre est très important
	 */
    private List<Symbole> enfants;

    /**
	 * Permet de créer une séquence déjà remplie
	 * Utile quand une règle produit directement plusieurs symboles
     * L'autre constructeur construit une séquence vide
	 */
    public Sequence() 
    {
        this.enfants = new ArrayList<>();
    } 

    public Sequence(List<Symbole> enfants)
    {
        this.enfants = new ArrayList<>(enfants);
    }
      


    public List<Symbole> getEnfants()
    {
        return this.enfants;
    }

    public void add(Symbole symbole)
    {
        enfants.add(symbole);
    }

    
    /**
     * On parcourt les symboles dans l’ordre
     * ON interprète chaque symbole
     */
    @Override
    public void interpreter(Tortue tortue) 
    {
        for(Symbole symbole : enfants)
        {
            symbole.interpreter(tortue);
        }
    }


    /**
     * On crée une nouvelle séquence vide
     * On parcourt chaque symbole de la liste Enfants
     * Chaque symbole retourne une Sequence
     * ajouter tous les symboles de cette Sequence dans la nouvelle
     * @param un contexte
     * @return un symbole
     */
    @Override
       public Symbole developper(Contexte contexte) {
        Sequence nouveau = new Sequence();
        for(Symbole symbole : enfants) {
            // Développe chaque enfant - retourne un Symbole (peut être Sequence ou SymboleTerminal)
            Symbole resultat = symbole.developper(contexte);
            
            // CORRECTION ICI : resultat est un Symbole, pas forcément une Sequence
            // On vérifie le type et on agit en conséquence
            if (resultat instanceof Sequence) {
                // Si c'est une Sequence, on ajoute tous ses enfants
                for (Symbole s : ((Sequence) resultat).getEnfants()) {
                    nouveau.add(s);
                }
            } else {
                // Si c'est un SymboleTerminal, on l'ajoute directement
                nouveau.add(resultat);
            }
        }
        return nouveau;
    }


    @Override
    public boolean estTerminal() 
    {
        return false;
    }

    /** Retourne la concaténation des textes de tous les symboles */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Symbole symbole : enfants) {
            sb.append(symbole.toString());
        }
        return sb.toString();
    }

    
}