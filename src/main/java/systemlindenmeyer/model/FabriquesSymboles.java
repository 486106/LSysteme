package systemlindenmeyer.model;

import java.util.Map;
import java.util.HashMap;
import systemlindenmeyer.model.symbole.SymboleTerminal;
import systemlindenmeyer.model.symbole.Sequence;
/**
 * Une classe pour :
 * Créer et réutiliser les symboles sans jamais les dupliquer inutilement
 */

public class FabriquesSymboles 
{
    /**
     * Clé : 'F', '+', '-', '[', ']'
    * Valeur : l’objet SymboleTerminal correspondant
     */
    private Map<Character, SymboleTerminal> cacheTerminaux;

    /**
     * Attribut statique qui sert au singleton
     */
    private static FabriquesSymboles instance;



    /**
     * Retourner l’unique instance de la fabrique
     */
    public static FabriquesSymboles getInstance()
    {
        if(instance == null)
        {
            instance = new FabriquesSymboles();
        }
        return instance;
    }

    private FabriquesSymboles() 
    {
        cacheTerminaux = new HashMap<>();
    }

    /**
     * Retourner le symbole terminal correspondant au caractère
     * containsKey() pour chercher à  obtenir la clé de Map
     * get() pour la valeur(le symboleTerminal ici)
     * put() pour ajouter dans le map une valeur
     * si le caractère est dans le cache
        retourner le symbole existant
        sinon
            créer un nouveau SymboleTerminal
            l’ajouter au cache
            retourner ce symbole
     *  @return un SymboleTerminal
     */
    
    public SymboleTerminal obtenirTerminal(char c)
    {
        if(cacheTerminaux.containsKey(c))
        {
            return cacheTerminaux.get(c);
        }else{
            SymboleTerminal symbole = new SymboleTerminal(c);
            cacheTerminaux.put(c,symbole);
            return symbole;
        }
    }



    /**
     * Créer une Sequence vide
     * Parcourir la chaîne caractère par caractère
     * Pour chaque caractère :
     *         demander le SymboleTerminal à la fabrique
     *         l’ajouter à la Sequence
     * Retourner la Sequence
     * La méthode charAt() de la classe de String Java renvoie le caractère à l'index spécifié d'une chaîne
     * @return une sequence
     */
    public Sequence creerSequenceDepuisTexte(String texte)
    {
        Sequence nouveau = new Sequence();
         for (int i = 0; i < texte.length(); i++) 
        {
            char c = texte.charAt(i);
            SymboleTerminal symbole = obtenirTerminal(c);
            nouveau.add(symbole);
        }
        return nouveau;
    }

    
}
