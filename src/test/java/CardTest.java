import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Verifies how a card code is parsed into color, rank, number, point value, and
// wild-ness. These are the building blocks every rule check relies on.
public class CardTest {

    @Test
    void parsesColors() {
        assertEquals("R", new Card("R5").getColor());
        assertEquals("Y", new Card("Y0").getColor());
        assertEquals("G", new Card("GS").getColor());
        assertEquals("B", new Card("B+2").getColor());
        assertEquals("", new Card("W").getColor(), "wild cards have no color");
    }

    @Test
    void parsesRanks() {
        assertEquals("NUMBER", new Card("R5").getRank());
        assertEquals("SKIP", new Card("RS").getRank());
        assertEquals("REVERSE", new Card("BR").getRank());
        assertEquals("DRAW_TWO", new Card("Y+2").getRank());
        assertEquals("WILD", new Card("W").getRank());
        assertEquals("WILD_DRAW_FOUR", new Card("W4").getRank());
    }

    @Test
    void parsesNumbers() {
        assertEquals(0, new Card("R0").getNumber());
        assertEquals(9, new Card("B9").getNumber());
        assertEquals(-1, new Card("RS").getNumber(), "non-number cards report -1");
    }

    @Test
    void reportsWildness() {
        assertTrue(new Card("W").isWild());
        assertTrue(new Card("W4").isWild());
        assertFalse(new Card("R5").isWild());
        assertFalse(new Card("GS").isWild());
    }

    @Test
    void scoresCardPointsForScoring() {
        assertEquals(5, new Card("R5").getPoints(), "number cards score face value");
        assertEquals(0, new Card("G0").getPoints());
        assertEquals(20, new Card("GS").getPoints(), "Skip is worth 20");
        assertEquals(20, new Card("BR").getPoints(), "Reverse is worth 20");
        assertEquals(20, new Card("Y+2").getPoints(), "Draw Two is worth 20");
        assertEquals(50, new Card("W").getPoints(), "Wild is worth 50");
        assertEquals(50, new Card("W4").getPoints(), "Wild Draw Four is worth 50");
    }
}
