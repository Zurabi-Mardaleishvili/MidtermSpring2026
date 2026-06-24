import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

// Verifies the engine defends itself against bad player choices instead of
// crashing: an out-of-range index or an illegal card costs a penalty card and
// the turn. (Interactive input is additionally validated by ConsoleUI, which
// re-prompts on bad input; these tests cover the engine's own guard rails.)
public class EngineRobustnessTest {

    @Test
    void outOfRangeIndexCostsAPenaltyAndTheTurn() {
        // The scripted player "chooses" index 5, but only holds one card.
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 5, "R"));
        state.addToHand(0, "R5");
        state.setUpCard("R3");

        boolean over = new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertFalse(over, "a penalty turn does not end the round");
        assertEquals(2, state.getHandSize(0), "P0 keeps its card and draws a penalty card");
        assertEquals(1, state.getCurrentPlayer(), "the turn passes to the next player");
    }

    @Test
    void illegalCardChoiceCostsAPenaltyAndTheTurn() {
        // The scripted player picks index 0, which is not a legal play on R3.
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "R"));
        state.addToHand(0, "G7"); // illegal on R3 (different color and number)
        state.setUpCard("R3");

        boolean over = new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertFalse(over, "an illegal play does not end the round");
        assertEquals(2, state.getHandSize(0), "P0 keeps the illegal card and draws a penalty card");
        assertEquals(1, state.getCurrentPlayer(), "the turn passes to the next player");
    }
}
