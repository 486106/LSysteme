package systemlindenmeyer.controller;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.Group;

import systemlindenmeyer.model.FabriquesSymboles;
import systemlindenmeyer.model.LSysteme;
import systemlindenmeyer.model.regle.RegleSimple;
import systemlindenmeyer.model.regle.RegleStochastique;
import systemlindenmeyer.model.symbole.Symbole;
import systemlindenmeyer.view.affichage.PanneauControle;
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
    private  final PanneauControle panneauControle;
    private static final double MARGE_BAS = 30;
    private static final double MARGE_HAUT = 20;
    private static final double MARGE_LATERALE = 20;
    private Boolean afficherFeuille = true;
    public ControleurPrincipal(Canvas canvas2D,
                               PanneauVisualiser3D visualiser3D, PanneauControle panneauControle) {
        this.canvas2D = canvas2D;
        this.visualiser3D = visualiser3D;
        this.panneauControle = panneauControle;
    }

    /**
     * méthode dessiner(), méthode principale pour le dessin
     */
   public void dessiner(String axiomeTexte,
                     double angle,
                     int iterations,
                     List<PanneauRegles.RegleUI> reglesUI,
                     boolean mode3D,boolean modeSec) {
    try {
        LSysteme systeme = construireSysteme(axiomeTexte, angle, reglesUI);
        
        Symbole resultat = systeme.generer(iterations);

        int nbSymboles = 0;
        if (resultat instanceof systemlindenmeyer.model.symbole.Sequence s) {
            nbSymboles = s.getEnfants().size();
        } else {
            nbSymboles = 1;
        }

        if (mode3D && nbSymboles > 50000) {
             throw new RuntimeException("Dessin 3D annulé : trop de segments (" + nbSymboles + "). Réduisez les itérations.");
        }

        /**
         * rendu graphique selon le mode d'affichage ( 2D ou 3D)
         */
        if (mode3D) {
            dessiner3D(resultat, angle,modeSec);
        } else {
            dessiner2D(resultat, angle);
        }

    } catch (RuntimeException e) {
        /**
         *Affiche l'erreur à l'utilisateur au lieu de faire planter l'application
         */
        afficherAlerte("Attention", e.getMessage());
    }
}

    /**
     * construction du system
     */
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

    /**
     * Mode d'affichage 2D
     */
    private void dessiner2D(Symbole resultat, double angle) {

        GraphicsContext gc = canvas2D.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas2D.getWidth(), canvas2D.getHeight());

        double pasBase = 10.0;

        double startX = canvas2D.getWidth() / 2.0;
        double startY = canvas2D.getHeight() - MARGE_BAS;

        double largeurUtile = canvas2D.getWidth() - 2 * MARGE_LATERALE;
        double hauteurUtile = canvas2D.getHeight() - MARGE_BAS - MARGE_HAUT;
        /**
         * Mesure de l'arbre avant le dessin pour éviter le débordement( version 2D)
         */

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

    /**
     * Mode d'affichage 3D
     */
    private void dessiner3D(Symbole resultat, double angle, boolean modeSec) {

        visualiser3D.clear();

        Group groupe = visualiser3D.getGroupe3D();

        double pasBase = 10.0;

        /**
         * Mesure de l'arbre avant le dessin pour éviter le débordement( version 3D)
         */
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
        /**
         * Limite de la taille de l'arbre
         */
        double scale = 400 / tailleMax;

        /**
         * Dessin suite a la mesure de l'arbre
         */
        Tortue3D tortue = new Tortue3D(groupe);

        tortue.setAngleRotation(angle);
        tortue.setLongueurPas(pasBase * scale);
        boolean sec= panneauControle.getModeSec().isSelected();
        tortue.setAfficherFeuille(!sec);
        resultat.interpreter(tortue);

        /**
         * Centrage de l'arbre pour une affichage stable
         */
        groupe.setTranslateX(0);
        groupe.setTranslateY(0);
        groupe.setTranslateZ(0);
    }

     /**
     * classe de mesure de l'arbre avant de dessiner( version 2D)
     */
    public static class BoundingTortue implements Tortue {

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
        @Override
        public void demiTour() {}
        @Override public void monter() {}
        @Override public void descendre() {}
        @Override public void roulerDroite() {}
        @Override public void roulerGauche() {}
        @Override public void setAngleRotation(double angle) { this.angle = angle; }
        @Override public void setLongueurPas(double longueur) { this.pas = longueur; }
        @Override public void reset() { pile.clear(); }
    }

    /**
     * classe de le mesure de l'arbre 3D avant dessin
     */
    public static class BoundingTortue3D implements Tortue {

        double x, y, z;

        double[] H = {0, -1, 0};
        double[] L = {-1, 0, 0};
        double[] U = {0, 0, 1};

        double pas, angle;

        double minX, maxX, minY, maxY, minZ, maxZ;

        Stack<double[][]> pile = new Stack<>();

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

            x += pas * H[0];
            y += pas * H[1];
            z += pas * H[2];

            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);

            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);

            minZ = Math.min(minZ, z);
            maxZ = Math.max(maxZ, z);
        }
        @Override
        public void avancerSansTracer() {
            x += pas * H[0];
            y += pas * H[1];
            z += pas * H[2];

            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);

            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);

            minZ = Math.min(minZ, z);
            maxZ = Math.max(maxZ, z);
        }
        @Override
        public void demiTour() {

            H[0] = -H[0];
            H[1] = -H[1];
            H[2] = -H[2];
        }
        @Override
        public void tournerDroite() {

            double rad = Math.toRadians(angle);

            double[] H2 = {
                    H[0]*Math.cos(rad) + L[0]*Math.sin(rad),
                    H[1]*Math.cos(rad) + L[1]*Math.sin(rad),
                    H[2]*Math.cos(rad) + L[2]*Math.sin(rad)
            };

            double[] L2 = {
                    -H[0]*Math.sin(rad) + L[0]*Math.cos(rad),
                    -H[1]*Math.sin(rad) + L[1]*Math.cos(rad),
                    -H[2]*Math.sin(rad) + L[2]*Math.cos(rad)
            };

            H = H2;
            L = L2;
        }

        @Override
        public void tournerGauche() {

            double rad = Math.toRadians(angle);

            double[] H2 = {
                    H[0]*Math.cos(rad) - L[0]*Math.sin(rad),
                    H[1]*Math.cos(rad) - L[1]*Math.sin(rad),
                    H[2]*Math.cos(rad) - L[2]*Math.sin(rad)
            };

            double[] L2 = {
                    H[0]*Math.sin(rad) + L[0]*Math.cos(rad),
                    H[1]*Math.sin(rad) + L[1]*Math.cos(rad),
                    H[2]*Math.sin(rad) + L[2]*Math.cos(rad)
            };

            H = H2;
            L = L2;
        }

        @Override
        public void monter() {

            double rad = Math.toRadians(angle);

            double[] H2 = {
                    H[0]*Math.cos(rad) - U[0]*Math.sin(rad),
                    H[1]*Math.cos(rad) - U[1]*Math.sin(rad),
                    H[2]*Math.cos(rad) - U[2]*Math.sin(rad)
            };

            double[] U2 = {
                    H[0]*Math.sin(rad) + U[0]*Math.cos(rad),
                    H[1]*Math.sin(rad) + U[1]*Math.cos(rad),
                    H[2]*Math.sin(rad) + U[2]*Math.cos(rad)
            };

            H = H2;
            U = U2;
        }

        @Override
        public void descendre() {

            double rad = Math.toRadians(angle);

            double[] H2 = {
                    H[0]*Math.cos(rad) + U[0]*Math.sin(rad),
                    H[1]*Math.cos(rad) + U[1]*Math.sin(rad),
                    H[2]*Math.cos(rad) + U[2]*Math.sin(rad)
            };

            double[] U2 = {
                    -H[0]*Math.sin(rad) + U[0]*Math.cos(rad),
                    -H[1]*Math.sin(rad) + U[1]*Math.cos(rad),
                    -H[2]*Math.sin(rad) + U[2]*Math.cos(rad)
            };

            H = H2;
            U = U2;
        }

        @Override
        public void roulerDroite() {}
        @Override
        public void roulerGauche() {}


        @Override
        public void sauvegarderEtat() {

            pile.push(new double[][]{
                    {x,y,z},
                    H.clone(),
                    L.clone(),
                    U.clone()
            });
        }

        @Override
        public void restaurerEtat() {

            if (!pile.isEmpty()) {

                double[][] e = pile.pop();

                x = e[0][0];
                y = e[0][1];
                z = e[0][2];

                H = e[1];
                L = e[2];
                U = e[3];
            }
        }

        @Override public void setAngleRotation(double angle){ this.angle = angle; }
        @Override public void setLongueurPas(double longueur){ this.pas = longueur; }
        @Override public void reset(){ pile.clear(); }
    }

    private void afficherAlerte(String titre, String message) {
    javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
    alert.setTitle(titre);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
    }
}