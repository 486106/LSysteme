package systemlindenmeyer.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import systemlindenmeyer.model.regle.RegleStochastique;
import systemlindenmeyer.model.symbole.Symbole;

public class RegleTest {

    @Test
    public void testRegleStochastiqueProbabilite() {
        FabriquesSymboles fabrique = FabriquesSymboles.getInstance();
        Symbole s1 = fabrique.creerSequenceDepuisTexte("A");
        RegleStochastique regle = new RegleStochastique('F', s1, 1.0); // 100% chance
        
        assertEquals("A", regle.getSuccesseur().toString().trim());
    }
}