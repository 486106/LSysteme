package systemlindenmeyer.view.affichage;

import java.util.List;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

/**
 * Panneau qui affiche des boutons d'exemples de L-systèmes.
 * Quand l'utilisateur clique sur un exemple, les valeurs sont envoyées
 * au reste de l'application via un callback.
 */
public class PanneauExemples {

    private final HBox conteneur;

    /**
     * Constructeur du panneau d'exemples.
     * Crée les boutons et associe une action à chacun.
     *
     * @param callback fonction appelée lorsqu'un exemple est sélectionné
     */
    public PanneauExemples(Consumer<Exemple> callback) {
        conteneur = new HBox(15);
        conteneur.setPadding(new Insets(10));
        conteneur.setAlignment(Pos.CENTER);

        for (int i = 1; i <= 8; i++) {
            int index = i;
            Button btn = new Button("Exemple " + i);
            btn.getStyleClass().add("example-button");
            btn.setPrefSize(120, 35);

            btn.setOnAction(e -> callback.accept(getExemple(index)));
            conteneur.getChildren().add(btn);
        }
    }

    /**
     * Retourne la vue du panneau.
     *
     * @return le conteneur contenant les boutons
     */
    public HBox getVue() {
        return conteneur;
    }

    /**
     * Classe qui représente un exemple de L-système.
     * Elle contient les paramètres nécessaires (axiome, angle, etc.).
     */
    public static class Exemple {
        public final String axiome;
        public final double angle;
        public final int iterations;
        public final List<String> regles;

        /**
         * Constructeur d'un exemple.
         *
         * @param a axiome
         * @param ang angle
         * @param it nombre d'itérations
         * @param r règles associées
         */
        public Exemple(String a, double ang, int it, List<String> r) {
            axiome = a;
            angle = ang;
            iterations = it;
            regles = r;
        }
    }

    /**
     * Retourne un exemple en fonction du numéro choisi.
     *
     * @param i numéro de l'exemple
     * @return un objet Exemple correspondant
     */
    private Exemple getExemple(int i) {

        return switch (i) {

            case 1 -> new Exemple(
                    "X",
                    22.5,
                    6,
                    List.of(
                            "X : F-[[&X]/+X]+F[+&FX]-X",
                            "F : FF"
                    )
            );

            case 2 -> new Exemple(
                    "X",
                    25,
                    6,
                    List.of(
                            "X : F[+X]F[-X]&X^X",
                            "F : FF"
                    )
            );

            case 3 -> new Exemple(
                    "X",
                    22,
                    6,
                    List.of(
                            "X : F[+X][-X][&X][^X]",
                            "F : FF"
                    )
            );

            case 4 -> new Exemple(
                    "X",
                    20,
                    5,
                    List.of(
                            "X : F[+X]F[-X]F[&X]F[^X]",
                            "F : FF"
                    )
            );

            case 5 -> new Exemple(
                    "F",
                    22.5,
                    4,
                    List.of("F:FF-[-F+F+F]+[+F-F-F]")
            );

            case 6 -> new Exemple(
                    "F-F-F",
                    120,
                    6,
                    List.of("F : F-F+F+F-F", "F : FF")
            );

            case 7 -> new Exemple(
                    "F",
                    35,
                    4,
                    List.of("F : F[+FF][-FF]F[-F][+F]F")
            );

            case 8 -> new Exemple(
                    "F+F+F+F",
                    90,
                    5,
                    List.of("F : F+F-F-FF+F+F-F")
            );

            default -> new Exemple(
                    "X",
                    22.5,
                    4,
                    List.of(
                            "X :  F[+X]F[-X]F[&X]F[^X]F[/X]F[\\X]",
                            "F : FF"
                    )
            );
        };
    }
}