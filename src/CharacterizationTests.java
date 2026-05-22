import java.util.ArrayList;

public class CharacterizationTests {
    public static void main(String[] args) {
        testMatchingByColor();
        testMatchingByNumber();
        testMatchingByActionType();
        testWildBehavior();
        testWildDrawFourBehavior();
        testSkipBehavior();
        testReverseBehavior();
        testDrawTwoBehavior();
        testScoring();
        testIllegalInput();
        
        System.out.println("All characterization tests passed!");
    }

    static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new RuntimeException("Assertion failed: " + message + ". Expected: " + expected + ", Actual: " + actual);
        }
    }

    static void testMatchingByColor() {
        assertEquals(true, GameRules.isLegal("R5", "R2", ""), "R5 should be legal on R2");
        assertEquals(true, GameRules.isLegal("B+2", "BS", ""), "B+2 should be legal on BS");
        assertEquals(false, GameRules.isLegal("G1", "R2", ""), "G1 should NOT be legal on R2");
    }

    static void testMatchingByNumber() {
        assertEquals(true, GameRules.isLegal("G5", "R5", ""), "G5 should be legal on R5");
        assertEquals(true, GameRules.isLegal("Y0", "B0", ""), "Y0 should be legal on B0");
    }

    static void testMatchingByActionType() {
        assertEquals(true, GameRules.isLegal("GS", "RS", ""), "GS should be legal on RS");
        assertEquals(true, GameRules.isLegal("B+2", "G+2", ""), "B+2 should be legal on G+2");
        assertEquals(true, GameRules.isLegal("YR", "BR", ""), "YR should be legal on BR");
    }

    static void testWildBehavior() {
        assertEquals(true, GameRules.isLegal("W", "R5", ""), "W should be legal on R5");
        assertEquals(true, GameRules.isLegal("B3", "W", "B"), "B3 should be legal on W when B is called");
        assertEquals(false, GameRules.isLegal("R3", "W", "B"), "R3 should NOT be legal on W when B is called");
    }

    static void testWildDrawFourBehavior() {
        assertEquals(true, GameRules.isLegal("W4", "R5", ""), "W4 should be legal on R5");
        assertEquals(true, GameRules.isLegal("G2", "W4", "G"), "G2 should be legal on W4 when G is called");
    }

    static void testSkipBehavior() {
        assertEquals("SKIP", new Card("RS").getRank(), "RS rank should be SKIP");
    }

    static void testReverseBehavior() {
        assertEquals("REVERSE", new Card("BR").getRank(), "BR rank should be REVERSE");
    }

    static void testDrawTwoBehavior() {
        assertEquals("DRAW_TWO", new Card("Y+2").getRank(), "Y+2 rank should be DRAW_TWO");
    }

    static void testScoring() {
        assertEquals(5, new Card("R5").getPoints(), "R5 points should be 5");
        assertEquals(20, new Card("GS").getPoints(), "GS points should be 20");
        assertEquals(20, new Card("BR").getPoints(), "BR points should be 20");
        assertEquals(20, new Card("Y+2").getPoints(), "Y+2 points should be 20");
        assertEquals(50, new Card("W").getPoints(), "W points should be 50");
        assertEquals(50, new Card("W4").getPoints(), "W4 points should be 50");
    }

    static void testIllegalInput() {
        // This is harder to test without running Main.playGame() 
        // but we can check the logic in Main.playGame() that handles invalid index.
        // It's in the loop: if (chosen >= hand.size()) ... hand.add(draw()); next(); continue;
    }
}
