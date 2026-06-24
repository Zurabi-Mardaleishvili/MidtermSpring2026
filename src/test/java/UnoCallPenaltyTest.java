import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Verifies UNO detection, the call, and the missed-call penalty. The timing rule
// used here: a play that leaves a player with one card requires them to call UNO
// immediately; if they don't, they draw two penalty cards before play continues
// (documented in docs/rules-supported.md).
public class UnoCallPenaltyTest {

    @Test
    void detectsTheOneCardState() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "R"));
        state.addToHand(0, "R5");
        assertTrue(state.isAtUno(0), "one card is the UNO state");

        state.addToHand(0, "R1");
        assertFalse(state.isAtUno(0), "two cards is not the UNO state");
    }

    @Test
    void callingUnoAvoidsPenalty() {
        // ScriptedPlayer.plays(...) calls UNO by default.
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "R"));
        state.addToHand(0, "R5"); // played
        state.addToHand(0, "R1"); // the surviving single card
        state.setUpCard("R3");

        boolean over = new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertFalse(over, "still one card left, the round is not over");
        assertEquals(1, state.getHandSize(0), "calling UNO means no penalty cards are drawn");
    }

    @Test
    void missingUnoCallDrawsTwoPenaltyCards() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.playsButForgetsUno("P0", 0));
        state.addToHand(0, "R5"); // played, leaving one card
        state.addToHand(0, "R1"); // the surviving single card
        state.setUpCard("R3");

        new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertEquals(3, state.getHandSize(0),
                "forgetting to call UNO costs a 2-card penalty (1 remaining + 2 drawn)");
        assertEquals(1, state.getCurrentPlayer(), "play still passes to the next player");
    }
}
