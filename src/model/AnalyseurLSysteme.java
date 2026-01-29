package model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.regle.RegleSimple;
import model.regle.RegleStochastique;
import model.symbole.Symbole;

/**
 * Analyseur pour lire les fichiers de description de L-Systèmes.
 * Format: F:F[+F][-F]:60 (avec pourcentage à la fin)
 */
public class AnalyseurLSysteme {
    private FabriquesSymboles fabrique;

    public AnalyseurLSysteme() {
        this.fabrique = FabriquesSymboles.getInstance();
    }

    /**
     * Analyse un fichier .lsys et crée un L-Système correspondant.
     */
    public LSysteme analyserFichier(String cheminFichier) throws IOException {
        BufferedReader lecteur = new BufferedReader(new FileReader(cheminFichier));
        String ligne;
        
        String nom = null;
        Symbole axiom = null;
        double angle = 25.0; // Valeur par défaut
        
        // Map temporaire pour stocker les règles pendant l'analyse
        Map<Character, List<RegleTemporaire>> reglesParSymbole = new HashMap<>();
        
        while ((ligne = lecteur.readLine()) != null) {
            ligne = ligne.trim();
            if (ligne.isEmpty() || ligne.startsWith("#")) continue;
            
            if (ligne.startsWith("axiom:")) {
                axiom = fabrique.creerSequenceDepuisTexte(ligne.substring(6).trim());
            } 
            else if (ligne.startsWith("angle:")) {
                angle = Double.parseDouble(ligne.substring(6).trim());
            }
            else if (ligne.startsWith("name:")) {
                nom = ligne.substring(5).trim();
            }
            else if (ligne.contains(":")) {
                analyserLigneRegle(ligne, reglesParSymbole);
            }
        }
        lecteur.close();
        
        if (nom == null) nom = "Systeme";
        if (axiom == null) {
            axiom = fabrique.creerSequenceDepuisTexte("F");
        }
        
        // Crée le L-Système
        LSysteme systeme = new LSysteme(nom, axiom, angle);
        
        // Traite les règles groupées par symbole
        traiterReglesGroupées(reglesParSymbole, systeme);
        
        return systeme;
    }
    
    /**
     * Analyse une ligne de règle.
     * Formats: F:F[+F][-F] ou F:F[+F][-F]:60
     */
 private void analyserLigneRegle(String ligne, Map<Character, List<RegleTemporaire>> reglesParSymbole)
 {

    //  Trouver le premier :
    int premierDeuxPoints = ligne.indexOf(':');
    if (premierDeuxPoints == -1) return;

    // Prédécesseur
    char predecesseur = ligne.substring(0, premierDeuxPoints).trim().charAt(0);

    // Reste après le premier :
    String reste = ligne.substring(premierDeuxPoints + 1).trim();

    //  Chercher une probabilité (dernier :)
    double probabilite = 100.0;
    int dernierDeuxPoints = reste.lastIndexOf(':');

    String productionTexte;

    if (dernierDeuxPoints != -1) {
        // Il y a une probabilité
        productionTexte = reste.substring(0, dernierDeuxPoints).trim();
        String probaTexte = reste.substring(dernierDeuxPoints + 1).trim();

        try {
            probabilite = Double.parseDouble(probaTexte);
        } catch (NumberFormatException e) {
            probabilite = 100.0;
        }
    } else {
        // Pas de probabilité
        productionTexte = reste;
    }

    //  Créer la production
    Symbole production = fabrique.creerSequenceDepuisTexte(productionTexte);

    //  Stocker temporairement
    RegleTemporaire info = new RegleTemporaire(predecesseur, production, probabilite);

    reglesParSymbole
        .computeIfAbsent(predecesseur, k -> new ArrayList<>())
        .add(info);
}

    
    /**
     * Traite les règles groupées par symbole.
     * - 1 règle → RegleSimple
     * - Plusieurs règles → RegleStochastique (vérifie somme = 100%)
     */
    private void traiterReglesGroupées(Map<Character, List<RegleTemporaire>> reglesParSymbole, LSysteme systeme) {
        for (Map.Entry<Character, List<RegleTemporaire>> entry : reglesParSymbole.entrySet()) {
            char symbole = entry.getKey();
            List<RegleTemporaire> infos = entry.getValue();
            
            if (infos.size() == 1) {
                // Une seule règle → RegleSimple
                RegleTemporaire info = infos.get(0);
                RegleSimple regle = new RegleSimple(symbole, info.production);
                systeme.ajouterRegle(regle);
            } 
            else {
                // Plusieurs règles → RegleStochastique
                verifierSommeProbabilites(infos, symbole);
                
                // Crée une règle stochastique
                RegleStochastique regleStoch = new RegleStochastique(symbole, null, 0);
                
                // Ajoute chaque option
                for (RegleTemporaire info : infos) {
                    double probaNormalisee = info.probabilite / 100.0;
                    regleStoch.ajouterOption(info.production, probaNormalisee);
                }
                
                systeme.ajouterRegle(regleStoch);
            }
        }
    }
    
    /**
     * Vérifie que la somme des probabilités pour un symbole = 100%.
     */
    private void verifierSommeProbabilites(List<RegleTemporaire> infos, char symbole) {
        double somme = 0.0;
        for (RegleTemporaire info : infos) {
            somme += info.probabilite;
        }
        
        // Tolérance de 0.1% pour les erreurs d'arrondi
        if (Math.abs(somme - 100.0) > 0.1) {
            throw new IllegalArgumentException(
                String.format("Somme des probabilités pour '%c' = %.1f%% (doit être 100%%)", 
                             symbole, somme));
        }
    }
    
    /**
     * Classe interne pour stocker temporairement les infos des règles.
     */
    private static class RegleTemporaire {
        char predecesseur;
        Symbole production;
        double probabilite; // En pourcentage (ex: 60.0 pour 60%)
        
        RegleTemporaire(char predecesseur, Symbole production, double probabilite) {
            this.predecesseur = predecesseur;
            this.production = production;
            this.probabilite = probabilite;
        }
    }
}
