package systemlindenmeyer.view.affichage;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class PanneauRegles {

    public static class RegleUI {
        public final String regle;
        public final double pourcentage;
        public RegleUI(String r, double p) { regle = r; pourcentage = p; }
    }

    private final VBox root = new VBox(8);
    private final VBox liste = new VBox(6);
    private final Button ajouter = new Button("+ Ajouter règle");

    public PanneauRegles() {
        root.setPadding(new Insets(5));
        root.getStyleClass().add("rules-panel");

        ajouter.getStyleClass().add("add-rule-button");
        ajouter.setOnAction(e -> ajouterLigne(true));

        ajouterLigne(false);
        root.getChildren().addAll(liste, ajouter);
    }
   
   private void ajouterLigne(boolean supprimable) {
    TextField r = new TextField();
    r.setPromptText("F : FF");
    r.setPrefWidth(180);
    r.getStyleClass().add("rule-field");

    TextField p = new TextField();
    p.setPromptText("%");
    p.setPrefWidth(50);
    p.getStyleClass().add("percent-field");
    
    // Si c'est la première ligne et non supprimable, préremplir avec 100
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
 
    public List<RegleUI> getRegles() {
    List<RegleUI> res = new ArrayList<>();
    double somme = 0;

    for (var n : liste.getChildren()) {
        HBox l = (HBox) n;
        
        // Récupérer la règle
        String regleTexte = ((TextField) l.getChildren().get(0)).getText();
        
        // Récupérer le pourcentage
        TextField champPourcent = (TextField) l.getChildren().get(1);
        String pourcentTexte = champPourcent.getText();
        
        double pourcentage;
        
        // Si le champ pourcentage est vide, mettre 100
        if (pourcentTexte == null || pourcentTexte.trim().isEmpty()) {
            pourcentage = 100.0;
            champPourcent.setText("100"); // Pour afficher 100
        } else {
            pourcentage = Double.parseDouble(pourcentTexte);
        }
        
        somme += pourcentage;
        res.add(new RegleUI(regleTexte, pourcentage));
    }

    // Vérifier la somme seulement s'il y a plusieurs règles
    if (res.size() > 1 && Math.abs(somme - 100) > 0.01) {
        throw new IllegalArgumentException(
            "La somme des pourcentages doit être 100% (actuelle: " + somme + "%)"
        );
    }
    
    return res;
}
    public void clearAll() {
        liste.getChildren().clear();
        ajouterLigne(false);
    }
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

    public void chargerReglesV2(List<String[]> reglesInfo) {//juste ici c'est une liste de string{Regles,Proba} mais chaque liste comme un tableau
        liste.getChildren().clear();
        for (int i = 0; i < reglesInfo.size(); i++) {
            ajouterLigne(i != 0); 
            HBox ligne = (HBox) liste.getChildren().get(liste.getChildren().size() - 1);
        
            TextField champRegle = (TextField) ligne.getChildren().get(0);
            TextField champPourcent = (TextField) ligne.getChildren().get(1);

            champRegle.setText(reglesInfo.get(i)[0]);    // ici le 0 est la valeur de la règle
            champPourcent.setText(reglesInfo.get(i)[1]); // ici le 1 est la valeur du pourcentage
        }
    }


}
