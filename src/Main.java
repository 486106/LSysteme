

import model.symbole.*;
import model.regle.*;
import model.*;
import java.util.*;


public class Main {

    public static void main(String[] args) {
     /* 
        //  Fabrique
        FabriquesSymboles fabrique = FabriquesSymboles.getInstance();

        //  Axiome : F
        Symbole axiom = fabrique.creerSequenceDepuisTexte("X");

        //  Création du L-System
        LSysteme lsysteme = new LSysteme("Test", axiom, 90);

        //  Règle : F -> F+F
        Sequence successeur = fabrique.creerSequenceDepuisTexte("FXF");
        RegleSimple regleF = new RegleSimple('X', successeur);

        lsysteme.ajouterRegle(regleF);

        //  Génération
        Symbole resultat = lsysteme.generer(2);

        //  Affichage
        System.out.println("Résultat final :");
        System.out.println(resultat);

    */
   try {
            //  Créer l’analyseur
            AnalyseurLSysteme analyseur = new AnalyseurLSysteme();

            //  Charger le fichier .lsys
            LSysteme systeme = analyseur.analyserFichier(
                "src/test/exemples/arbre_stochastique.lsys"
            );

            //  Générer le L-system (ex: 4 itérations)
            int iterations = 4;
            Symbole resultat = systeme.generer(iterations);

            //  Afficher la séquence finale
            System.out.println("=== L-System : " + systeme.getNom() + " ===");
            System.out.println("Itérations : " + iterations);
            System.out.println("Résultat final :");
            System.out.println(resultat);

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du L-system :");
            e.printStackTrace();
        }
   
    }
}
