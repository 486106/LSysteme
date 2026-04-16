package systemlindenmeyer.view.tortue;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.Cylinder;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;

import java.util.Stack;

public class Tortue3D implements Tortue {

    private double x, y, z;

    /**
     * Les vecteurs d'orientation
     */
    private double[] H = {0, -1, 0};
    private double[] L = {-1, 0, 0};
    private double[] U = {0, 0, 1};

    private double angle;
    private double pas = 8;
    private Boolean afficherFeuille = true;
    private int profondeur = 0;
    private int nbfeuilles = 0;
    private final int MAX_FEUILLES = 4000;
    private final Group groupe3D;
    private final Stack<EtatTortue3D> pile = new Stack<>();

    private final double niveauSol = 150;

    public Tortue3D(Group groupe3D) {

        this.groupe3D = groupe3D;

        this.x = 0;
        this.y = niveauSol;
        this.z = 0;
    }

    /**
     * Faire avancer la tortue 3D en dissinant un segment
     * Mise a jour de la position
     */

    @Override
    public void avancer() {
/**
 * Calcul de nouvelle position selon le vecteur H
 */
        double newX = x + pas * H[0];
        double newY = y + pas * H[1];
        double newZ = z + pas * H[2];

        profondeur++;
/**
 * Calcul du rayon du cylindre avec diminution progressive selon la profondeur
 */
        double rayonBase = 4.0;
        double rayon = Math.max(0.6, rayonBase * Math.pow(0.85, profondeur));

        Cylinder segment = new Cylinder(rayon, pas);

        PhongMaterial bois = new PhongMaterial();
        bois.setDiffuseColor(Color.web("#5D4037"));
        segment.setMaterial(bois);
/**
 * Positionnement du cylindre au milieu du segment tracé
 */
        segment.setTranslateX((x + newX) / 2);
        segment.setTranslateY((y + newY) / 2);
        segment.setTranslateZ((z + newZ) / 2);

        alignerCylinder(segment, x, y, z, newX, newY, newZ);

        groupe3D.getChildren().add(segment);

        // feuilles
        double proba = 0.08 + (profondeur * 0.015);
        if (afficherFeuille && profondeur > 5 && rayon < 2 && Math.random() < proba) {
            ajouterFeuillage(newX, newY, newZ);
        }

        x = newX;
        y = newY;
        z = newZ;
    }

    @Override
    public void avancerSansTracer() {
        x = x + pas * H[0];
        y = y + pas * H[1];
        z = z + pas * H[2];

    }

    /**
     * Orientation du cylindre pour suivre la direction du deplacement
     */

    private void alignerCylinder(Cylinder cyl,
                                 double x1, double y1, double z1,
                                 double x2, double y2, double z2) {

        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;

        double longueur = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (longueur == 0) return;

        dx /= longueur;
        dy /= longueur;
        dz /= longueur;

        double[] axeY = {0, 1, 0};

        double rx = axeY[1] * dz - axeY[2] * dy;
        double ry = axeY[2] * dx - axeY[0] * dz;
        double rz = axeY[0] * dy - axeY[1] * dx;

        double dot = axeY[0] * dx + axeY[1] * dy + axeY[2] * dz;

        dot = Math.max(-1, Math.min(1, dot));

        double angle = Math.toDegrees(Math.acos(dot));

        cyl.getTransforms().add(new Rotate(angle, rx, ry, rz));
    }

    /**
     * Creation des feuilles
     */

    private void ajouterFeuillage(double x, double y, double z) {
        if (profondeur < 3) {
            return;
        }
        int nb = 2 + (int) Math.random() * 3;
        for (int i = 0; i < nb; i++) {
            double taille = 1.5 + Math.random();
            Box feuille = new Box(taille, taille * 0.2, taille);

            PhongMaterial vert = new PhongMaterial();
            vert.setDiffuseColor(Color.color(
                    0.1,
                    0.7 + Math.random() * 0.3,
                    0.1
            ));

            feuille.setMaterial(vert);

            feuille.setTranslateX(x + (Math.random() - 0.5) * 10);
            feuille.setTranslateY(y + (Math.random() - 0.5) * 10);
            feuille.setTranslateZ(z + (Math.random() - 0.5) * 10);
            feuille.setRotationAxis(Rotate.X_AXIS);
            feuille.setRotate(Math.random() * 360);
            groupe3D.getChildren().add(feuille);
        }
    }

    /**
     * Les differentes rotations
     */

    @Override
    public void tournerGauche() {
        rotationU(angle);
    }

    @Override
    public void tournerDroite() {
        rotationU(-angle);
    }

    @Override
    public void monter() {
        rotationL(-angle);
    }

    @Override
    public void descendre() {
        rotationL(angle);
    }

    // ROLL
    @Override
    public void roulerGauche() {
        rotationH(angle);
    }

    @Override
    public void roulerDroite() {
        rotationH(-angle);
    }

    // DEMI TOUR
    @Override
    public void demiTour() {
        rotationU(180);
    }

    /**
     * Rotation suivant le vecteur U
     */

    private void rotationU(double a) {

        double r = Math.toRadians(a);

        double[] newH = {
                H[0] * Math.cos(r) + L[0] * Math.sin(r),
                H[1] * Math.cos(r) + L[1] * Math.sin(r),
                H[2] * Math.cos(r) + L[2] * Math.sin(r)
        };

        double[] newL = {
                -H[0] * Math.sin(r) + L[0] * Math.cos(r),
                -H[1] * Math.sin(r) + L[1] * Math.cos(r),
                -H[2] * Math.sin(r) + L[2] * Math.cos(r)
        };

        H = newH;
        L = newL;
    }

    /**
     * Rotation suivant le vecteur L
     */

    private void rotationL(double a) {

        double r = Math.toRadians(a);

        double[] newH = {
                H[0] * Math.cos(r) - U[0] * Math.sin(r),
                H[1] * Math.cos(r) - U[1] * Math.sin(r),
                H[2] * Math.cos(r) - U[2] * Math.sin(r)
        };

        double[] newU = {
                H[0] * Math.sin(r) + U[0] * Math.cos(r),
                H[1] * Math.sin(r) + U[1] * Math.cos(r),
                H[2] * Math.sin(r) + U[2] * Math.cos(r)
        };

        H = newH;
        U = newU;
    }

    /**
     * Rotation suivant le vecteur H
     */

    private void rotationH(double a) {

        double r = Math.toRadians(a);

        double[] newL = {
                L[0] * Math.cos(r) + U[0] * Math.sin(r),
                L[1] * Math.cos(r) + U[1] * Math.sin(r),
                L[2] * Math.cos(r) + U[2] * Math.sin(r)
        };

        double[] newU = {
                -L[0] * Math.sin(r) + U[0] * Math.cos(r),
                -L[1] * Math.sin(r) + U[1] * Math.cos(r),
                -L[2] * Math.sin(r) + U[2] * Math.cos(r)
        };

        L = newL;
        U = newU;
    }

    /**
     * Pile de sauvegarde
     */

    @Override
    public void sauvegarderEtat() {

        pile.push(new EtatTortue3D(x, y, z, H, L, U, profondeur));
    }

    @Override
    public void restaurerEtat() {

        if (!pile.isEmpty()) {

            EtatTortue3D e = pile.pop();

            x = e.getX();
            y = e.getY();
            z = e.getZ();

            H = e.getH();
            L = e.getL();
            U = e.getU();

            profondeur = e.getProfondeur();
        }
    }

    @Override
    public void setAngleRotation(double angle) {
        this.angle = angle;
    }

    @Override
    public void setLongueurPas(double longueur) {
        this.pas = longueur;
    }

    public void setAfficherFeuille(Boolean afficherFeuille) {
        this.afficherFeuille = afficherFeuille;
    }

    @Override
    public void reset() {
        pile.clear();
        profondeur = 0;
        nbfeuilles = 0;
    }
}