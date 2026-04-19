package systemlindenmeyer.model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import systemlindenmeyer.model.regle.RegleSimple;
import systemlindenmeyer.model.regle.RegleStochastique;
import systemlindenmeyer.model.symbole.Symbole;

/**
 * Analyseur pour traiter les chaînes du système Lindenmayer.
 * Cette classe parse et valide les règles et symboles d'un axiome.
 */
public class AnalyseurLSysteme {
    private FabriquesSymboles fabrique;

    public AnalyseurLSysteme() {
        this.fabrique = FabriquesSymboles.getInstance();
    }

   
    public LSysteme analyserFichier(String cheminFichier) throws IOException {
        BufferedReader lecteur = new BufferedReader(new FileReader(cheminFichier));
        String ligne;

        String nom = null;
        Symbole axiom = null;
        double angle = 25.0; 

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

        LSysteme systeme = new LSysteme(nom, axiom, angle);

        traiterReglesGroupées(reglesParSymbole, systeme);

        return systeme;
    }

    
    private void analyserLigneRegle(String ligne, Map<Character, List<RegleTemporaire>> reglesParSymbole)
    {

        int premierDeuxPoints = ligne.indexOf(':');
        if (premierDeuxPoints == -1) return;

        char predecesseur = ligne.substring(0, premierDeuxPoints).trim().charAt(0);

        String reste = ligne.substring(premierDeuxPoints + 1).trim();

        double probabilite = 100.0;
        int dernierDeuxPoints = reste.lastIndexOf(':');

        String productionTexte;

        if (dernierDeuxPoints != -1) {
            
            productionTexte = reste.substring(0, dernierDeuxPoints).trim();
            String probaTexte = reste.substring(dernierDeuxPoints + 1).trim();

            try {
                probabilite = Double.parseDouble(probaTexte);
            } catch (NumberFormatException e) {
                probabilite = 100.0;
            }
        } else {
            
            productionTexte = reste;
        }

        
        Symbole production = fabrique.creerSequenceDepuisTexte(productionTexte);

        RegleTemporaire info = new RegleTemporaire(predecesseur, production, probabilite);

        reglesParSymbole
                .computeIfAbsent(predecesseur, k -> new ArrayList<>())
                .add(info);
    }


  
    private void traiterReglesGroupées(Map<Character, List<RegleTemporaire>> reglesParSymbole, LSysteme systeme) {
        for (Map.Entry<Character, List<RegleTemporaire>> entry : reglesParSymbole.entrySet()) {
            char symbole = entry.getKey();
            List<RegleTemporaire> infos = entry.getValue();

            if (infos.size() == 1) {
                
                RegleTemporaire info = infos.get(0);
                RegleSimple regle = new RegleSimple(symbole, info.production);
                systeme.ajouterRegle(regle);
            }
            else {
                
                verifierSommeProbabilites(infos, symbole);

                RegleStochastique regleStoch = new RegleStochastique(symbole, null, 0);

                for (RegleTemporaire info : infos) {
                    double probaNormalisee = info.probabilite / 100.0;
                    regleStoch.ajouterOption(info.production, probaNormalisee);
                }

                systeme.ajouterRegle(regleStoch);
            }
        }
    }

    
    private void verifierSommeProbabilites(List<RegleTemporaire> infos, char symbole) {
        double somme = 0.0;
        for (RegleTemporaire info : infos) {
            somme += info.probabilite;
        }

        if (Math.abs(somme - 100.0) > 0.1) {
            throw new IllegalArgumentException(
                    String.format("Somme des probabilités pour '%c' = %.1f%% (doit être 100%%)",
                            symbole, somme));
        }
    }

  
    private static class RegleTemporaire {
        char predecesseur;
        Symbole production;
        double probabilite; 

        RegleTemporaire(char predecesseur, Symbole production, double probabilite) {
            this.predecesseur = predecesseur;
            this.production = production;
            this.probabilite = probabilite;
        }
    }
}
