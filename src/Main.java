

import model.symbole.*;
import model.regle.*;
import model.*;
import java.util.*;


public class Main {

    public static void main(String[] args) {

        // 1️⃣ Fabrique
        FabriquesSymboles fabrique = FabriquesSymboles.getInstance();

        // 2️⃣ Axiome : F
        Symbole axiom = fabrique.creerSequenceDepuisTexte("F");

        // 3️⃣ Création du L-System
        LSysteme lsysteme = new LSysteme("Test", axiom, 90);

        // 4️⃣ Règle : F -> F+F
        Sequence successeur = fabrique.creerSequenceDepuisTexte("FX+[F-F]+F");
        RegleSimple regleF = new RegleSimple('F', successeur);

        lsysteme.ajouterRegle(regleF);

        // 5️⃣ Génération
        Symbole resultat = lsysteme.generer(3);

        // 6️⃣ Affichage
        System.out.println("Résultat final :");
        System.out.println(resultat);
    }
}
