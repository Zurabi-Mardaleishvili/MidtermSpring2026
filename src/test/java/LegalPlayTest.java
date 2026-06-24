import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Verifies GameRules.isLegal across every way a card can be playable, plus that
// illegal plays are rejected.
public class LegalPlayTest {

    @Test
    void matchesByColor() {
        assertTrue(GameRules.isLegal("R5", "R2", ""), "R5 matches R2 by color");
        assertTrue(GameRules.isLegal("B+2", "BS", ""), "same color, different rank is legal");
    }

    @Test
    void matchesByNumber() {
        assertTrue(GameRules.isLegal("G5", "R5", ""), "G5 matches R5 by number");
        assertTrue(GameRules.isLegal("Y0", "B0", ""), "0 matches 0 across colors");
    }

    @Test
    void matchesByActionType() {
        assertTrue(GameRules.isLegal("GS", "RS", ""), "Skip matches Skip");
        assertTrue(GameRules.isLegal("YR", "BR", ""), "Reverse matches Reverse");
        assertTrue(GameRules.isLegal("B+2", "G+2", ""), "Draw Two matches Draw Two");
    }

    @Test
    void wildCardsAreAlwaysPlayable() {
        assertTrue(GameRules.isLegal("W", "R5", ""), "Wild is playable on anything");
        assertTrue(GameRules.isLegal("W4", "G+2", ""), "Wild Draw Four is playable on anything");
    }

    @Test
    void calledColorDrivesLegalityAfterWild() {
        assertTrue(GameRules.isLegal("B3", "W", "B"), "B3 is legal when B was called");
        assertFalse(GameRules.isLegal("R3", "W", "B"), "R3 is not legal when B was called");
        assertTrue(GameRules.isLegal("G2", "W4", "G"), "called color applies to W4 too");
    }

    @Test
    void illegalPlaysAreRejected() {
        assertFalse(GameRules.isLegal("G1", "R2", ""), "different color and number is illegal");
        assertFalse(GameRules.isLegal("B7", "R3", ""), "no match at all is illegal");
        // A number card does NOT match an action card of the same color slot by "rank".
        assertFalse(GameRules.isLegal("G5", "RS", ""), "number does not match a Skip");
    }
}
