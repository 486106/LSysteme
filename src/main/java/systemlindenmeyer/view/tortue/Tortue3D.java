package systemlindenmeyer.view.tortue;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Cylinder;
import javafx.scene.transform.Rotate;

import java.util.Stack;

public class Tortue3D implements Tortue {

    private double x, y, z;
    private double yaw = -90;
    private double pitch = 0;

    private double angle;
    private double pas = 8;

    private int profondeur = 0;

    private final Group groupe3D;
    private final Stack<EtatTortue3D> pile = new Stack<>();

    private final double niveauSol = 150;

    public Tortue3D(Group groupe3D) {
        this.groupe3D = groupe3D;
        this.x = 0;
        this.y = niveauSol;
        this.z = 0;
    }

    @Override
    public void avancer() {
    

        double yaw = Math.toRadians(this.yaw);
        double pitch = Math.toRadians(this.pitch);

        double newX = x + pas * Math.cos(pitch) * Math.cos(yaw);
        double newY = y + pas * Math.cos(pitch) * Math.sin(yaw);
        double newZ = z + pas * Math.sin(pitch);

        profondeur++;
        double rayonBase = 6.0;
        double rayon = Math.max(0.8, rayonBase / (1 + profondeur * 0.15));

        Cylinder segment = new Cylinder(rayon, pas);

        PhongMaterial bois = new PhongMaterial();
        bois.setDiffuseColor(Color.web("#5D4037"));  
        bois.setSpecularColor(Color.web("#3E2723"));  
        segment.setMaterial(bois);

        segment.setTranslateX((x + newX) / 2);
        segment.setTranslateY((y + newY) / 2);
        segment.setTranslateZ((z + newZ) / 2);

        segment.getTransforms().addAll(
                new Rotate(-this.yaw, Rotate.Y_AXIS),
                new Rotate(this.pitch, Rotate.X_AXIS)
        );

        groupe3D.getChildren().add(segment);

        if (rayon <= 1.8) {
            ajouterFeuillage(newX, newY, newZ);
        }

        x = newX;
        y = newY;
        z = newZ;
    }

    @Override
    public void avancerSansTracer() {

        double yawRad = Math.toRadians(this.yaw);
        double pitchRad = Math.toRadians(this.pitch);

        double newX = x + pas * Math.cos(pitchRad) * Math.cos(yawRad);
        double newY = y + pas * Math.cos(pitchRad) * Math.sin(yawRad);
        double newZ = z + pas * Math.sin(pitchRad);

        x = newX;
        y = newY;
        z = newZ;
    }

    private void ajouterFeuillage(double x, double y, double z) {

        Cylinder feuille = new Cylinder(0.9, 7);
        PhongMaterial vert = new PhongMaterial();
        vert.setDiffuseColor(Color.GREEN);
        vert.setSpecularColor(Color.web("#006400"));
        feuille.setMaterial(vert);

        feuille.setTranslateX(x);
        feuille.setTranslateY(y);
        feuille.setTranslateZ(z);

        groupe3D.getChildren().add(feuille);
    }

    @Override
    public void tournerDroite() { yaw += angle; }

    @Override
    public void tournerGauche() { yaw -= angle; }

    @Override
    public void monter() {
        pitch += angle;
    }

    @Override
    public void descendre() {
        pitch -= angle;
    }

    @Override
    public void sauvegarderEtat() {
        pile.push(new EtatTortue3D(x, y, z, yaw, pitch, profondeur));
    }

    @Override
    public void restaurerEtat() {
        if (!pile.isEmpty()) {
            EtatTortue3D e = pile.pop();
            x = e.getX();
            y = e.getY();
            z = e.getZ();
            yaw = e.getYaw();
            pitch = e.getPitch();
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

    @Override
    public void reset() {
        pile.clear();
        profondeur = 0;
    }
}