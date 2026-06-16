import java.util.List;
import java.util.Random;
import java.util.Scanner;

//Characterization tests for the current UNO behavior.
public class CharacterizationTests {
    public static void main(String[] args) {
        // Rule and card characterization
        testMatchingByColor();
        testMatchingByNumber();
        testMatchingByActionType();
        testWildBehavior();
        testWildDrawFourBehavior();
        testSkipRank();
        testReverseRank();
        testDrawTwoRank();
        testScoringValues();

        // Action-card effects executed directly through GameEngine
        testSkipThroughEngine();
        testReverseThroughEngine();
        testDrawTwoThroughEngine();
        testWildDrawFourThroughEngine();

        // Scoring and an input edge case
        testScoringThroughEngine();
        testScorerInIsolation();
        testInvalidIndexPenaltyThroughEngine();

        System.out.println("All characterization tests passed!");
    }

    static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new RuntimeException("Assertion failed: " + message + ". Expected: " + expected + ", Actual: " + actual);
        }
    }

    // Rule and card characterization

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

    static void testSkipRank() {
        assertEquals("SKIP", new Card("RS").getRank(), "RS rank should be SKIP");
    }

    static void testReverseRank() {
        assertEquals("REVERSE", new Card("BR").getRank(), "BR rank should be REVERSE");
    }

    static void testDrawTwoRank() {
        assertEquals("DRAW_TWO", new Card("Y+2").getRank(), "Y+2 rank should be DRAW_TWO");
    }

    static void testScoringValues() {
        assertEquals(5, new Card("R5").getPoints(), "R5 points should be 5");
        assertEquals(20, new Card("GS").getPoints(), "GS points should be 20");
        assertEquals(20, new Card("BR").getPoints(), "BR points should be 20");
        assertEquals(20, new Card("Y+2").getPoints(), "Y+2 points should be 20");
        assertEquals(50, new Card("W").getPoints(), "W points should be 50");
        assertEquals(50, new Card("W4").getPoints(), "W4 points should be 50");
    }

    // Action-card effects executed directly through GameEngine

    static void testSkipThroughEngine() {
        GameState state = threePlayerState(new ScriptedPlayer("P0", 0, "R"));
        state.addToHand(0, "RS");
        state.addToHand(0, "R1"); // keep a card so the game continues and the effect runs
        state.setUpCard("R3");

        boolean over = new GameEngine(state, quietUI()).playTurn();

        assertEquals(false, over, "playing a skip should not end the game");
        assertEquals(2, state.getCurrentPlayer(), "skip should jump past P1 to P2");
        assertEquals(1, state.getHandSize(0), "P0 should have one card left after playing skip");
    }

    static void testReverseThroughEngine() {
        GameState state = threePlayerState(new ScriptedPlayer("P0", 0, "R"));
        state.addToHand(0, "RR");
        state.addToHand(0, "R1");
        state.setUpCard("R3");

        new GameEngine(state, quietUI()).playTurn();

        assertEquals(-1, state.getDirection(), "reverse should flip the play direction");
        assertEquals(2, state.getCurrentPlayer(), "reverse with 3 players should move backward to P2");
    }

    static void testDrawTwoThroughEngine() {
        GameState state = threePlayerState(new ScriptedPlayer("P0", 0, "R"));
        state.addToHand(0, "R+2");
        state.addToHand(0, "R1");
        state.setUpCard("R3");

        new GameEngine(state, quietUI()).playTurn();

        assertEquals(2, state.getHandSize(1), "the victim P1 should draw exactly two cards");
        assertEquals(2, state.getCurrentPlayer(), "draw two should also skip the victim's turn");
    }

    static void testWildDrawFourThroughEngine() {
        GameState state = threePlayerState(new ScriptedPlayer("P0", 0, "G"));
        state.addToHand(0, "W4");
        state.addToHand(0, "R1");
        state.setUpCard("R3");

        new GameEngine(state, quietUI()).playTurn();

        assertEquals("G", state.getCalledColor(), "playing W4 should set the called color");
        assertEquals(4, state.getHandSize(1), "the victim P1 should draw exactly four cards");
        assertEquals(2, state.getCurrentPlayer(), "wild draw four should also skip the victim's turn");
    }

    // Scoring and an input edge case

    static void testScoringThroughEngine() {
        GameState state = threePlayerState(new ScriptedPlayer("P0", 0, "R"));
        state.addToHand(0, "R5");  // P0's only card. playing it wins the round
        state.addToHand(1, "GS");  // 20
        state.addToHand(1, "B7");  // 7
        state.addToHand(2, "W");   // 50
        state.setUpCard("R3");

        boolean over = new GameEngine(state, quietUI()).playTurn();

        assertEquals(true, over, "emptying the hand should end the game");
        assertEquals(77, state.getScores()[0], "winner scores the sum of opponents' cards (20+7+50)");
    }

    static void testScorerInIsolation() {
        GameState state = threePlayerState(new ScriptedPlayer("P0", 0, "R"));
        state.addToHand(1, "Y9");   // 9
        state.addToHand(2, "B+2");  // 20

        assertEquals(29, new Scorer().scoreRound(state, 0), "scorer sums the non-winner hands");
    }

    static void testInvalidIndexPenaltyThroughEngine() {
        // an out-of-range index costs a penalty card and the turn.
        GameState state = threePlayerState(new ScriptedPlayer("P0", 5, "R")); // index 5 is invalid
        state.addToHand(0, "R5"); // only one card (index 0)
        state.setUpCard("R3");

        boolean over = new GameEngine(state, quietUI()).playTurn();

        assertEquals(false, over, "a penalty turn should not end the game");
        assertEquals(2, state.getHandSize(0), "P0 keeps its card and gains a penalty card");
        assertEquals(1, state.getCurrentPlayer(), "the turn passes to the next player after a penalty");
    }

    // Test helpers

//Builds a deterministic 3-player position (currentPlayer 0, direction 1, empty hands).
    static GameState threePlayerState(Player first) {
        GameState state = new GameState(new Random(0));
        state.addPlayer(first);
        state.addPlayer(new ScriptedPlayer("P1", -1, "R"));
        state.addPlayer(new ScriptedPlayer("P2", -1, "R"));
        return state;
    }

    static ConsoleUI quietUI() {
        return new ConsoleUI(true, new Scanner(System.in));
    }

//A player whose moves are fixed in advance so engine turns are deterministic.
    static class ScriptedPlayer implements Player {
        private final String name;
        private final int choice;        // card index to play, or -1 to draw
        private final String colorToCall;

        ScriptedPlayer(String name, int choice, String colorToCall) {
            this.name = name;
            this.choice = choice;
            this.colorToCall = colorToCall;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean isHuman() {
            return false;
        }

        @Override
        public int chooseCard(List<String> hand, String upCard, String calledColor) {
            return choice;
        }

        @Override
        public String callColor(List<String> hand) {
            return colorToCall;
        }

        @Override
        public boolean shouldPlayDrawnCard(String drawnCard, String upCard, String calledColor) {
            return false;
        }
    }
}
