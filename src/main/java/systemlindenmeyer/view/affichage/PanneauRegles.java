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
            double v = Double.parseDouble(((TextField) l.getChildren().get(1)).getText());
            somme += v;
            res.add(new RegleUI(
                    ((TextField) l.getChildren().get(0)).getText(), v));
        }

        if (Math.abs(somme - 100) > 0.01)
            throw new IllegalArgumentException("Somme ≠ 100%");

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


}
