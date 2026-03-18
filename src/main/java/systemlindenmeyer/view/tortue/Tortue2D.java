package systemlindenmeyer.view.tortue;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.Stack;

public class Tortue2D implements Tortue {

    private double x, y;
    private double direction = -90;
    private double pas = 10;
    private double angleRotation = 25;

    private final GraphicsContext gc;
    private final Stack<EtatTortue2D> pile = new Stack<>();

    public Tortue2D(GraphicsContext gc, double startX, double startY) {
        this.gc = gc;
        this.x = startX;
        this.y = startY;
        gc.setStroke(Color.GREEN);
        gc.setLineWidth(1);
    }

    @Override
    public void avancer() {
        double direction = Math.toRadians(this.direction);
        double newX = x + pas * Math.cos(direction);
        double newY = y + pas * Math.sin(direction);
        gc.strokeLine(x, y, newX, newY);
        x = newX; y = newY;
    }

    @Override
    public void avancerSansTracer(){
        double direction = Math.toRadians(this.direction);
        double newX = x + pas * Math.cos(direction);
        double newY = y + pas * Math.sin(direction);
       
        x = newX; y = newY;
    }

    @Override
    public void monter() {}

    @Override
    public void descendre() {}
    @Override public void tournerDroite() { direction += angleRotation; }
    @Override public void tournerGauche() { direction -= angleRotation; }

    @Override
    public void roulerDroite() {}

    @Override
    public void roulerGauche() {}
    /*@Override
    public void feuille() {}*/
    @Override
    public void demiTour() {}
    @Override public void sauvegarderEtat() {
        pile.push(new EtatTortue2D(x, y, direction));
    }

    @Override public void restaurerEtat() {
        if (!pile.isEmpty()) {
            EtatTortue2D e = pile.pop();
            x = e.getX(); y = e.getY(); direction = e.getDirection();
        }
    }

    @Override public void setAngleRotation(double a) { angleRotation = a; }
    @Override public void setLongueurPas(double l) { pas = l; }
    @Override public void reset() { pile.clear(); }
}
