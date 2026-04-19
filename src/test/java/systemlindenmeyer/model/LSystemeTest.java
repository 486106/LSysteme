package systemlindenmeyer.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import systemlindenmeyer.model.symbole.Symbole;
import systemlindenmeyer.model.regle.RegleSimple;

public class LSystemeTest {

    @Test
    public void testGenerationSimple() {
        FabriquesSymboles fabrique = FabriquesSymboles.getInstance();
        Symbole axiome = fabrique.creerSequenceDepuisTexte("F");
        LSysteme lsys = new LSysteme("Test", axiome, 90.0);
        lsys.ajouterRegle(new RegleSimple('F', fabrique.creerSequenceDepuisTexte("FF")));
        
        Symbole res = lsys.generer(2); // F -> FF -> FFFF
        assertEquals(4, ((systemlindenmeyer.model.symbole.Sequence)res).getEnfants().size());
    }

    @Test
    public void testTimeoutSecurite() {
        FabriquesSymboles fabrique = FabriquesSymboles.getInstance();
        Symbole axiome = fabrique.creerSequenceDepuisTexte("F");
        LSysteme lsys = new LSysteme("Stress", axiome, 90.0);
        lsys.ajouterRegle(new RegleSimple('F', fabrique.creerSequenceDepuisTexte("FFFFF")));
        
        // On teste une itération trop grande pour forcer le timeout (3s)
        assertThrows(RuntimeException.class, () -> lsys.generer(50));
    }

    @Test
    public void testCalculIteration() {
        FabriquesSymboles fab = FabriquesSymboles.getInstance();
        LSysteme lsys = new LSysteme("Test", fab.creerSequenceDepuisTexte("F"), 90.0);
        lsys.ajouterRegle(new RegleSimple('F', fab.creerSequenceDepuisTexte("FF")));
        
        Symbole result = lsys.generer(3); // F -> FF -> FFFF -> FFFFFFFF (8)
        assertEquals(8, result.toString().trim().length());
    }
}