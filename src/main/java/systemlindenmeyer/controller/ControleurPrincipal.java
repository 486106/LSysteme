package systemlindenmeyer.controller;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import systemlindenmeyer.model.FabriquesSymboles;
import systemlindenmeyer.model.LSysteme;
import systemlindenmeyer.model.regle.RegleSimple;
import systemlindenmeyer.model.regle.RegleStochastique;
import systemlindenmeyer.model.symbole.Symbole;
import systemlindenmeyer.view.affichage.PanneauRegles;
import systemlindenmeyer.view.tortue.EtatTortue;
import systemlindenmeyer.view.tortue.Tortue;
import systemlindenmeyer.view.tortue.Tortue2D;

import java.util.*;

public class ControleurPrincipal {

    private final Canvas canvas;

    private static final double MARGE_BAS = 30;
    private static final double MARGE_HAUT = 20;
    private static final double MARGE_LATERALE = 20;

    public ControleurPrincipal(Canvas canvas) {
        this.canvas = canvas;
    }

    public void dessiner(String axiomeTexte,
                         double angle,
                         int iterations,
                         List<PanneauRegles.RegleUI> reglesUI) {
        if(iterations > 8)
        {
            throw new IllegalArgumentException("Trop d'itérations !!!");
        }
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        FabriquesSymboles fabrique = FabriquesSymboles.getInstance();
        Symbole axiome = fabrique.creerSequenceDepuisTexte(axiomeTexte);
        LSysteme systeme = new LSysteme("L-System", axiome, angle);

        Map<Character, List<PanneauRegles.RegleUI>> map = new HashMap<>();

        for (var r : reglesUI) {
            if (!r.regle.contains(":")) {
                throw new IllegalArgumentException("Règle invalide : " + r.regle);
            }
            String[] parts = r.regle.split(":");
            char c = parts[0].trim().charAt(0);
            map.computeIfAbsent(c, k -> new ArrayList<>()).add(r);
        }

        for (var e : map.entrySet()) {
            char c = e.getKey();
            var list = e.getValue();

            if (list.size() == 1) {
                Symbole prod = fabrique.creerSequenceDepuisTexte(
                        list.get(0).regle.split(":")[1].trim()
                );
                systeme.ajouterRegle(new RegleSimple(c, prod));
            } else {
                RegleStochastique rs = new RegleStochastique(c, null, 0);
                for (var r : list) {
                    Symbole prod = fabrique.creerSequenceDepuisTexte(
                            r.regle.split(":")[1].trim()
                    );
                    rs.ajouterOption(prod, r.pourcentage / 100.0);
                }
                systeme.ajouterRegle(rs);
            }
        }

        

        double pasBase = 10.0;

        double startX = canvas.getWidth() / 2.0;
        double startY = canvas.getHeight() - MARGE_BAS;

        double largeurUtile = canvas.getWidth() - 2 * MARGE_LATERALE;
        double hauteurUtile = canvas.getHeight() - MARGE_BAS - MARGE_HAUT;



        BoundingTortue tortueMesure =
                new BoundingTortue(startX, startY, pasBase, angle);

        systeme.interpreter(tortueMesure, iterations);

        double largeur = tortueMesure.maxX - tortueMesure.minX;
        double hauteur = tortueMesure.maxY - tortueMesure.minY;

        if (largeur <= 0 || hauteur <= 0) return;

        double scale = Math.min(
                largeurUtile / largeur,
                hauteurUtile / hauteur
        );


        Tortue2D tortue = new Tortue2D(gc, startX, startY);
        tortue.setAngleRotation(angle);
        tortue.setLongueurPas(pasBase * scale);

        systeme.interpreter(tortue, iterations);
    }


    private static class BoundingTortue implements Tortue {

        double x, y, direction;
        double pas, angle;

        double minX, maxX, minY, maxY;
        Stack<EtatTortue> pile = new Stack<>();

        BoundingTortue(double x, double y, double pas, double angle) {
            this.x = x;
            this.y = y;
            this.direction = -90; 
            this.pas = pas;
            this.angle = angle;

            minX = maxX = x;
            minY = maxY = y;
        }

        @Override
        public void avancer() {
            double rad = Math.toRadians(direction);
            x += pas * Math.cos(rad);
            y += pas * Math.sin(rad);

            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
        }

        @Override public void tournerDroite() { direction += angle; }
        @Override public void tournerGauche() { direction -= angle; }

        @Override
        public void sauvegarderEtat() {
            pile.push(new EtatTortue(x, y, direction));
        }

        @Override
        public void restaurerEtat() {
            if (!pile.isEmpty()) {
                EtatTortue e = pile.pop();
                x = e.getX();
                y = e.getY();
                direction = e.getDirection();
            }
        }

        @Override public void setAngleRotation(double angle) { this.angle = angle; }
        @Override public void setLongueurPas(double longueur) { this.pas = longueur; }
        @Override public void reset() { pile.clear(); }
    }
}
