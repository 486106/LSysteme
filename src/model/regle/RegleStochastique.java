package model.regle;

import java.util.ArrayList;
import java.util.List;
import model.Contexte;
import model.symbole.Symbole;
import model.symbole.SymboleTerminal;

/**
 * Règle stochastique avec plusieurs options.
 */
public class RegleStochastique implements Regle {
    private char predecesseur;
    private List<OptionRegle> options;
    private double sommeProbabilites;
    
    /**
     * Constructeur pour initialiser une règle stochastique vide.
     */
    public RegleStochastique(char predecesseur, Symbole production, double probabilite) {
        this.predecesseur = predecesseur;
        this.options = new ArrayList<>();
        this.sommeProbabilites = 0.0;
        
        // Si une production initiale est fournie, l'ajouter
        if (production != null) {
            ajouterOption(production, probabilite);
        }
    }
    
    /**
     * Ajoute une option à cette règle stochastique.
     */
    public void ajouterOption(Symbole production, double probabilite) {
        if (production == null) {
            throw new IllegalArgumentException("La production ne peut pas être null");
        }
        if (probabilite <= 0 || probabilite > 1.0) {
            throw new IllegalArgumentException("La probabilité doit être entre 0 et 1");
        }
        if (sommeProbabilites + probabilite > 1.0 + 0.001) {
            throw new IllegalStateException(
                String.format("Somme des probabilités dépasse 1.0 (actuel: %.3f)", 
                             sommeProbabilites + probabilite));
        }
        
        options.add(new OptionRegle(production, probabilite));
        sommeProbabilites += probabilite;
    }
    
    @Override
    public boolean correspond(Symbole symbole, Contexte contexte) {
        if (!(symbole instanceof SymboleTerminal)) return false;
        char lettre = ((SymboleTerminal) symbole).getLettre();
        
        // Vérifie si c'est le bon symbole ET si une option est choisie aléatoirement
        if (lettre != predecesseur) return false;
        
        // Pour une règle stochastique, on vérifie la probabilité
        double tirage = Math.random();
        double cumulative = 0.0;
        
        for (OptionRegle option : options) {
            cumulative += option.probabilite;
            if (tirage <= cumulative) {
                return true; // Cette option est choisie
            }
        }
        return false; // Aucune option choisie (ne devrait pas arriver)
    }
    
    @Override
    public Symbole appliquer(Symbole symbole, Contexte contexte) {
        if (options.isEmpty()) {
            throw new IllegalStateException("La règle stochastique n'a aucune option");
        }
        
        // Choisit une option aléatoirement
        double tirage = Math.random();
        double cumulative = 0.0;
        
        for (OptionRegle option : options) {
            cumulative += option.probabilite;
            if (tirage <= cumulative) {
                return option.production;
            }
        }
        
        // Par sécurité, retourne la dernière option
        return options.get(options.size() - 1).production;
    }
    
    @Override
    public char getPredecesseur() {
        return predecesseur;
    }
    
    @Override
    public Symbole getSuccesseur() {
        if (options.isEmpty()) return null;
        return options.get(0).production;
    }
    
    /**
     * Classe interne pour une option.
     */
    public static class OptionRegle {
        private Symbole production;
        private double probabilite;
        
        public OptionRegle(Symbole production, double probabilite) {
            this.production = production;
            this.probabilite = probabilite;
        }
        
        public Symbole getProduction() {
            return production;
        }
        
        public double getProbabilite() {
            return probabilite;
        }
        
        @Override
        public String toString() {
            return String.format("%.1f%%: %s", probabilite * 100, production.toString());
        }
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(predecesseur).append(" → {");
        
        for (int i = 0; i < options.size(); i++) {
            sb.append(options.get(i));
            if (i < options.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("}");
        
        return sb.toString();
    }
}
