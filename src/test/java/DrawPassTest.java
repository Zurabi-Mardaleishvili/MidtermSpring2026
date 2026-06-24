import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

// Verifies the draw/pass flow. This project uses the "draw one, then play it
// immediately if legal, otherwise pass" variant (see docs/rules-supported.md).
// In a hand-built position the deck is empty, so a draw deterministically yields
// the wild fallback card, which lets these tests assert both branches.
public class DrawPassTest {

    @Test
    void playerDrawsThenPassesAndTurnAdvances() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.drawsAndPasses("P0"));
        state.addToHand(0, "R5");
        state.setUpCard("R3");

        boolean over = new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertFalse(over, "drawing and passing does not end the round");
        assertEquals(2, state.getHandSize(0), "P0 keeps its card and the drawn card");
        assertEquals(1, state.getCurrentPlayer(), "the turn passes to the next player after a pass");
    }

    @Test
    void playerMayPlayADrawnCardWhenLegal() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.drawsAndPlays("P0", "G"));
        state.addToHand(0, "R5");
        state.setUpCard("R3");

        new GameEngine(state, TestSupport.quietUI()).playTurn();

        // The drawn wild card is legal and the player chose to play it.
        assertEquals("W", state.getUpCard(), "the drawn wild card was played onto the pile");
        assertEquals("G", state.getCalledColor(), "playing the drawn wild set the chosen color");
        assertEquals(1, state.getHandSize(0), "only the original card remains in hand");
        assertEquals(1, state.getCurrentPlayer(), "play passes to the next player after the turn");
    }
}
