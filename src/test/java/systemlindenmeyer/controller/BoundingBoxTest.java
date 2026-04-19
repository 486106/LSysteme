package systemlindenmeyer.controller;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BoundingBoxTest {

    @Test
    public void testBoundingBox2D() {
        // Test d'un déplacement simple : avance de 10
        ControleurPrincipal.BoundingTortue tortue = new ControleurPrincipal.BoundingTortue(0, 0, 10, 90);
        tortue.avancer(); 
        
        assertTrue(tortue.maxY <= 0); // On vérifie qu'on a bien bougé vers le haut
        assertEquals(10, Math.abs(tortue.maxY - tortue.minY));
    }
}