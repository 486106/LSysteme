package systemlindenmeyer.model;

import systemlindenmeyer.model.symbole.Symbole;
import systemlindenmeyer.model.symbole.Sequence;
import systemlindenmeyer.model.regle.Regle;
import systemlindenmeyer.view.tortue.Tortue;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Représente un système de Lindenmayer.
 * Permet de générer et interpréter des structures fractales
 * à partir d’un axiome et de règles de production.
 */
public class LSysteme {
    private String nom;
    private Symbole axiom;
    private double angle;
    private Map<Character, List<Regle>> regles;
    
    public LSysteme(String nom, Symbole axiom, double angle) {
        this.nom = nom;
        this.axiom = axiom;
        this.angle = angle;
        this.regles = new HashMap<>();
    }
    
    /**
     * Méthode de génération - APPELLE-LA "generer()" dans Main.java
     */
public Symbole generer(int iterations) {
    if (iterations < 0) {
        throw new IllegalArgumentException("Le nombre d'itérations doit être >= 0");
    }
    
    long debut = System.currentTimeMillis();

    final long TEMPS_MAX = 3000; 
   
    final int MAX_SYMBOLS = 1_000_000;

    Symbole courant = axiom;

    for (int i = 0; i < iterations; i++) {
       
        List<Symbole> symbolesList = new ArrayList<>();
        if (courant instanceof Sequence) {
            symbolesList.addAll(((Sequence) courant).getEnfants());
        } else {
            symbolesList.add(courant);
        }
        if (symbolesList.size() > MAX_SYMBOLS) {
            throw new RuntimeException("Trop de symboles pour la mémoire vive . ");
        }
        List<Symbole> resultats = new ArrayList<>();
        for (Symbole symbole : symbolesList) {
             
            if (System.currentTimeMillis() - debut > TEMPS_MAX) {
                throw new RuntimeException("Calcul trop long (itérations trop grandes)");
            }
            List<Symbole> tempList = new ArrayList<>();
            tempList.add(symbole);
            Contexte contexte = new Contexte(tempList, regles);

            Symbole developpe = symbole.developper(contexte);

            if (developpe instanceof Sequence) {
                resultats.addAll(((Sequence) developpe).getEnfants());
            } else {
                resultats.add(developpe);
            }
           
        }
        courant = new Sequence(resultats);
    }
    return courant;
}
    
    public void interpreter(Tortue tortue, int iterations) {
        Symbole aInterpreter = generer(iterations);
        tortue.setAngleRotation(angle);
        aInterpreter.interpreter(tortue);
    }
    
    public String getNom() { return nom; }
    public Symbole getAxiom() { return axiom; }
    public double getAngle() { return angle; }
    public Map<Character, List<Regle>> getRegles() { return regles; }
    
    public void ajouterRegle(Regle regle) {
        char cle = regle.getPredecesseur();
        if (!regles.containsKey(cle)) {
            regles.put(cle, new ArrayList<>());
        }
        regles.get(cle).add(regle);
    }
}
