package systemlindenmeyer.controller;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.Group;

import systemlindenmeyer.model.FabriquesSymboles;
import systemlindenmeyer.model.LSysteme;
import systemlindenmeyer.model.regle.RegleSimple;
import systemlindenmeyer.model.regle.RegleStochastique;
import systemlindenmeyer.model.symbole.Symbole;
import systemlindenmeyer.view.affichage.PanneauRegles;
import systemlindenmeyer.view.affichage.PanneauVisualiser3D;
import systemlindenmeyer.view.tortue.EtatTortue2D;
import systemlindenmeyer.view.tortue.Tortue;
import systemlindenmeyer.view.tortue.Tortue2D;
import systemlindenmeyer.view.tortue.Tortue3D;

import java.util.*;

public class ControleurPrincipal {

    private final Canvas canvas2D;
    private final PanneauVisualiser3D visualiser3D;

    private static final double MARGE_BAS = 30;
    private static final double MARGE_HAUT = 20;
    private static final double MARGE_LATERALE = 20;

    public ControleurPrincipal(Canvas canvas2D,
                               PanneauVisualiser3D visualiser3D) {
        this.canvas2D = canvas2D;
        this.visualiser3D = visualiser3D;
    }

    public void dessiner(String axiomeTexte,
                         double angle,
                         int iterations,
                         List<PanneauRegles.RegleUI> reglesUI,
                         boolean mode3D) {

        LSysteme systeme = construireSysteme(axiomeTexte, angle, reglesUI);
        Symbole resultat = systeme.generer(iterations);

        if (mode3D) {
            dessiner3D(resultat, angle);
        } else {
            dessiner2D(resultat, angle);
        }
    }

    private LSysteme construireSysteme(String axiomeTexte,
                                       double angle,
                                       List<PanneauRegles.RegleUI> reglesUI) {

        FabriquesSymboles fabrique = FabriquesSymboles.getInstance();
        Symbole axiome = fabrique.creerSequenceDepuisTexte(axiomeTexte);

        LSysteme systeme = new LSysteme("L-System", axiome, angle);

        Map<Character, List<PanneauRegles.RegleUI>> map = new HashMap<>();

        for (PanneauRegles.RegleUI r : reglesUI) {
            String[] parts = r.regle.split(":");
            char c = parts[0].trim().charAt(0);
            map.computeIfAbsent(c, k -> new ArrayList<>()).add(r);
        }

        for (var e : map.entrySet()) {

            if (e.getValue().size() == 1) {

                Symbole prod = fabrique.creerSequenceDepuisTexte(
                        e.getValue().get(0).regle.split(":")[1].trim());

                systeme.ajouterRegle(new RegleSimple(e.getKey(), prod));

            } else {

                RegleStochastique rs =
                        new RegleStochastique(e.getKey(), null, 0);

                for (var r : e.getValue()) {

                    Symbole prod = fabrique.creerSequenceDepuisTexte(
                            r.regle.split(":")[1].trim());

                    rs.ajouterOption(prod, r.pourcentage / 100.0);
                }

                systeme.ajouterRegle(rs);
            }
        }

        return systeme;
    }

    private void dessiner2D(Symbole resultat, double angle) {

        GraphicsContext gc = canvas2D.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas2D.getWidth(), canvas2D.getHeight());

        double pasBase = 10.0;

        double startX = canvas2D.getWidth() / 2.0;
        double startY = canvas2D.getHeight() - MARGE_BAS;

        double largeurUtile = canvas2D.getWidth() - 2 * MARGE_LATERALE;
        double hauteurUtile = canvas2D.getHeight() - MARGE_BAS - MARGE_HAUT;

        BoundingTortue tortueMesure =
                new BoundingTortue(startX, startY, pasBase, angle);

        resultat.interpreter(tortueMesure);

        double largeur = tortueMesure.maxX - tortueMesure.minX;
        double hauteur = tortueMesure.maxY - tortueMesure.minY;

        largeur = Math.max(largeur, 1);
        hauteur = Math.max(hauteur, 1);

        double scale = Math.min(
                largeurUtile / largeur,
                hauteurUtile / hauteur
        );

        Tortue2D tortue = new Tortue2D(gc, startX, startY);
        tortue.setAngleRotation(angle);
        tortue.setLongueurPas(pasBase * scale);

        resultat.interpreter(tortue);
    }

    private void dessiner3D(Symbole resultat, double angle) {

        visualiser3D.clear();

        Group groupe = visualiser3D.getGroupe3D();

        double pasBase = 10.0;

        BoundingTortue3D tortueMesure =
                new BoundingTortue3D(0, 0, 0, pasBase, angle);

        resultat.interpreter(tortueMesure);

        double largeur = tortueMesure.maxX - tortueMesure.minX;
        double hauteur = tortueMesure.maxY - tortueMesure.minY;
        double profondeur = tortueMesure.maxZ - tortueMesure.minZ;

        largeur = Math.max(largeur, 1);
        hauteur = Math.max(hauteur, 1);
        profondeur = Math.max(profondeur, 1);

        double tailleMax = Math.max(Math.max(largeur, hauteur), profondeur);

        double scale = 400 / tailleMax;

        Tortue3D tortue = new Tortue3D(groupe);

        tortue.setAngleRotation(angle);
        tortue.setLongueurPas(pasBase * scale);

        resultat.interpreter(tortue);

        groupe.setTranslateX(0);
        groupe.setTranslateY(0);
        groupe.setTranslateZ(0);
    }

    private static class BoundingTortue implements Tortue {

        double x, y, direction;
        double pas, angle;

        double minX, maxX, minY, maxY;

        Stack<EtatTortue2D> pile = new Stack<>();

        BoundingTortue(double x, double y,
                       double pas, double angle) {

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
        @Override
        public void avancerSansTracer() {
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
            pile.push(new EtatTortue2D(x, y, direction));
        }

        @Override
        public void restaurerEtat() {
            if (!pile.isEmpty()) {
                EtatTortue2D e = pile.pop();
                x = e.getX();
                y = e.getY();
                direction = e.getDirection();
            }
        }
        @Override public void monter() {}
        @Override public void descendre() {}
        @Override public void setAngleRotation(double angle) { this.angle = angle; }
        @Override public void setLongueurPas(double longueur) { this.pas = longueur; }
        @Override public void reset() { pile.clear(); }
    }
    private static class BoundingTortue3D implements Tortue {

        double x, y, z;
        double yaw = -90;
        double pitch = 0;
        double pas, angle;

        double minX, maxX, minY, maxY, minZ, maxZ;

        Stack<double[]> pile = new Stack<>();

        BoundingTortue3D(double x, double y, double z,
                         double pas, double angle) {

            this.x = x;
            this.y = y;
            this.z = z;
            this.pas = pas;
            this.angle = angle;

            minX = maxX = x;
            minY = maxY = y;
            minZ = maxZ = z;
        }

        @Override
        public void avancer() {

            double yawRad = Math.toRadians(yaw);
            double pitchRad = Math.toRadians(pitch);

            x += pas * Math.cos(pitchRad) * Math.cos(yawRad);
            y += pas * Math.cos(pitchRad) * Math.sin(yawRad);
            z += pas * Math.sin(pitchRad);

            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
            minZ = Math.min(minZ, z);
            maxZ = Math.max(maxZ, z);
        }

        @Override
        public void avancerSansTracer() {

            double yawRad = Math.toRadians(yaw);
            double pitchRad = Math.toRadians(pitch);

            x += pas * Math.cos(pitchRad) * Math.cos(yawRad);
            y += pas * Math.cos(pitchRad) * Math.sin(yawRad);
            z += pas * Math.sin(pitchRad);

            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
            minZ = Math.min(minZ, z);
            maxZ = Math.max(maxZ, z);
        }

        @Override public void tournerDroite() { yaw += angle; }
        @Override public void tournerGauche() { yaw -= angle; }

        @Override public void monter() { pitch += angle; }
        @Override public void descendre() { pitch -= angle; }

        @Override
        public void sauvegarderEtat() {
            pile.push(new double[]{x, y, z, yaw, pitch});
        }

        @Override
        public void restaurerEtat() {
            if (!pile.isEmpty()) {
                double[] e = pile.pop();
                x = e[0];
                y = e[1];
                z = e[2];
                yaw = e[3];
                pitch = e[4];
            }
        }

        @Override public void setAngleRotation(double angle) { this.angle = angle; }
        @Override public void setLongueurPas(double longueur) { this.pas = longueur; }
        @Override public void reset() { pile.clear(); }
    }
}