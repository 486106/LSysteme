package systemlindenmeyer.view.affichage;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.*;

/**
 * Panneau permettant de gérer les règles du L-système.
 * L'utilisateur peut ajouter, modifier ou supprimer des règles,
 * ainsi que définir un pourcentage pour chacune.
 */
public class PanneauRegles {

    /**
     * Classe qui représente une règle avec son pourcentage.
     */
    public static class RegleUI {
        public final String regle;
        public final double pourcentage;

        /**
         * Constructeur d'une règle.
         *
         * @param r texte de la règle
         * @param p pourcentage associé
         */
        public RegleUI(String r, double p) {
            regle = r;
            pourcentage = p;
        }
    }

    private final VBox root = new VBox(8);
    private final VBox liste = new VBox(6);
    private final Button ajouter = new Button("+ Ajouter règle");

    /**
     * Constructeur du panneau des règles.
     * Initialise l'interface et ajoute une première ligne.
     */
    public PanneauRegles() {
        root.setPadding(new Insets(5));
        root.getStyleClass().add("rules-panel");

        ajouter.getStyleClass().add("add-rule-button");
        ajouter.setOnAction(e -> ajouterLigne(true));

        ajouterLigne(false);
        root.getChildren().addAll(liste, ajouter);
    }

    /**
     * Ajoute une ligne pour saisir une règle.
     *
     * @param supprimable indique si la ligne peut être supprimée
     */
    private void ajouterLigne(boolean supprimable) {
        TextField r = new TextField();
        r.setPromptText("F : FF");
        r.setPrefWidth(180);
        r.getStyleClass().add("rule-field");

    TextField p = new TextField();
    p.setPromptText("%");
    p.setPrefWidth(50);
    p.getStyleClass().add("percent-field");

       /**
        * Pourcentage =100% si une seule règle
        */
    if (!supprimable) {
        p.setText("100");
    }

    HBox ligne = new HBox(5, r, p);

    if (supprimable) {
        Button x = new Button("✕");
        x.getStyleClass().add("delete-rule-button");
        x.setOnAction(e -> liste.getChildren().remove(ligne));
        ligne.getChildren().add(x);
    }

    liste.getChildren().add(ligne);
}
    public VBox getVue() { return root; }
 
    public List<RegleUI> getRegles() 
    {
        List<RegleUI> res = new ArrayList<>();
        // Utilisation d'une Map pour grouper les sommes par symbole
        Map<Character, Double> sommesParSymbole = new HashMap<>();

        for (var n : liste.getChildren()) {
            HBox l = (HBox) n;
            String regleTexte = ((TextField) l.getChildren().get(0)).getText().trim();
            if (regleTexte.isEmpty()) continue;

            // On récupère le précurseur (le premier caractère avant le ':')
            char precurseur = regleTexte.split(":")[0].trim().charAt(0);

            TextField champPourcent = (TextField) l.getChildren().get(1);
            String pourcentTexte = champPourcent.getText();
            
            double pourcentage;
            if (pourcentTexte == null || pourcentTexte.trim().isEmpty()) {
                pourcentage = 100.0;
                champPourcent.setText("100");
            } else {
                pourcentage = Double.parseDouble(pourcentTexte);
            }
            
            // On accumule la somme pour CE symbole précis
            sommesParSymbole.put(precurseur, sommesParSymbole.getOrDefault(precurseur, 0.0) + pourcentage);
            res.add(new RegleUI(regleTexte, pourcentage));
        }

        // Validation : on vérifie chaque groupe
        for (Map.Entry<Character, Double> entry : sommesParSymbole.entrySet()) {
            double total = entry.getValue();
            // Si on a plusieurs règles pour le même symbole, ça doit faire 100%
            // Si on n'en a qu'une, on met 100% par défaut
            if (Math.abs(total - 100.0) > 0.1) {
                throw new IllegalArgumentException(
                    "La somme pour '" + entry.getKey() + "' doit être 100% (actuelle: " + total + "%)"
                );
            }
        }
        
        return res;
    }

    public void clearAll() {
        liste.getChildren().clear();
        ajouterLigne(false);
    }

    /**
     * Charge une liste de règles simples dans l'interface.
     * Les pourcentages sont répartis automatiquement.
     *
     * @param regles liste des règles sous forme de texte
     */
    public void chargerRegles(List<String> regles) {

        liste.getChildren().clear();

        double pourcentage = 100.0 / regles.size();

        for (int i = 0; i < regles.size(); i++) {

            boolean supprimable = (i != 0);
            ajouterLigne(supprimable);

            HBox ligne = (HBox) liste.getChildren()
                    .get(liste.getChildren().size() - 1);

            TextField champRegle = (TextField) ligne.getChildren().get(0);
            TextField champPourcent = (TextField) ligne.getChildren().get(1);

            champRegle.setText(regles.get(i));
            champPourcent.setText(String.valueOf(pourcentage));
        }
    }

    /**
     * Charge des règles avec leurs pourcentages (règles stochastiques).
     *
     * @param reglesInfo liste contenant {règle, pourcentage}
     */
    public void chargerReglesV2(List<String[]> reglesInfo) {
        liste.getChildren().clear();

        for (int i = 0; i < reglesInfo.size(); i++) {
            ajouterLigne(i != 0);

            HBox ligne = (HBox) liste.getChildren()
                    .get(liste.getChildren().size() - 1);

            TextField champRegle = (TextField) ligne.getChildren().get(0);
            TextField champPourcent = (TextField) ligne.getChildren().get(1);

            champRegle.setText(reglesInfo.get(i)[0]);
            champPourcent.setText(reglesInfo.get(i)[1]);
        }
    }
}