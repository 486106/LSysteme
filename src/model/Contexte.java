package model;

import model.symbole.Symbole;
import model.regle.Regle;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Une classe pour :
 * Savoir où on est dans la séquence pendant le développement.
 * Autrement dit :
 * quelle est la phrase actuelle
 * quel symbole on traite
 * quelles règles sont disponibles
 * @author Amen ATTIOGBE, Université de Caen Normandie, France
 */

public class Contexte 
{
    /**
     * Une liste de symbole à traiter
     */
    private List<Symbole> symboles;

    /**
     * Index de notre symbole courant en parcourant la liste de symbole
     */
    private int position;

    /**
     * Associer un symbole à une ou plusieurs règles
     */
    private Map<Character, List<Regle>> regles;

    public Contexte(List<Symbole> symboles, Map<Character, List<Regle>> regles)
    {
        this.symboles = symboles;
        this.regles = regles;
        this.position = 0;
    }

    /**
     * Retourner le symbole à la position actuelle
     * size() récupérer la taille de la liste ( si c'était un tableau, çà serait length)
     * si position < taille de la liste
          retourner symboles[position]
        sinon
            retourner null
     * @return une symbole
     */
    public Symbole obtenirSymboleCourant()
    {
        if(position<symboles.size)
        {
            return symboles.get(position);
        }else{
            return null;
        }
    }

    /**
     * Passer au symbole suivant
     */
    public void avancer()
    {
        position = position + 1;
    }


    /**
     * Retourner la règle applicable pour un symbole donné
     * récupérer la liste de règles associées au caractère
       si aucune règle → retourner null
       si une seule règle → retourner celle-ci
       si plusieurs règles → choisir (stochastique / contextuelle)
     * @param un caractère
     * @return une règle
     */
    public Regle obtenirRegle(char c)
    {
        List<Regle> liste = regles.get(c);
        if(liste == null || liste.isEmpty())
        {
            return null;
        }else{
                return liste.get(0);  // la première règle applicable
        }
    }
}