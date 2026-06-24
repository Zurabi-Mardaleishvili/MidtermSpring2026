import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Exercises each action/wild card by driving a single engine turn against a
// known position. Because the engine works on GameState (not console input),
// the effects can be asserted directly.
public class ActionCardTest {

    @Test
    void skipMakesNextPlayerLoseTurn() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "R"));
        state.addToHand(0, "RS");
        state.addToHand(0, "R1"); // keep a card so the round continues
        state.setUpCard("R3");

        boolean over = new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertFalse(over, "playing a Skip should not end the round");
        assertEquals(2, state.getCurrentPlayer(), "Skip jumps past P1 to P2");
    }


    @Test
    void reverseChangesDirectionWithThreePlayers() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "R"));
        state.addToHand(0, "RR");
        state.addToHand(0, "R1");
        state.setUpCard("R3");

        new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertEquals(-1, state.getDirection(), "Reverse flips the play direction");
        assertEquals(2, state.getCurrentPlayer(), "with 3 players, play moves backward to P2");
    }

    @Test
    void reverseActsAsSkipWithTwoPlayers() {
        GameState state = TestSupport.twoPlayerState(ScriptedPlayer.plays("P0", 0, "R"));
        state.addToHand(0, "RR");
        state.addToHand(0, "R1");
        state.setUpCard("R3");

        new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertEquals(-1, state.getDirection(), "direction still flips in a 2-player game");
        assertEquals(0, state.getCurrentPlayer(),
                "with 2 players, Reverse returns the turn to the player who played it (acts like Skip)");
    }


    @Test
    void drawTwoMakesNextPlayerDrawTwoAndLoseTurn() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "R"));
        state.addToHand(0, "R+2");
        state.addToHand(0, "R1");
        state.setUpCard("R3");

        new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertEquals(2, state.getHandSize(1), "victim P1 draws exactly two cards");
        assertEquals(2, state.getCurrentPlayer(), "victim P1 also loses the turn; play moves to P2");
    }


    @Test
    void wildLetsPlayerChooseColorAndPassesNormalTurn() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "G"));
        state.addToHand(0, "W");
        state.addToHand(0, "R1");
        state.setUpCard("R3");

        new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertEquals("G", state.getCalledColor(), "Wild sets the active color to the chosen color");
        assertEquals(1, state.getCurrentPlayer(), "after a Wild the next player takes a normal turn");
    }

    @Test
    void chosenWildColorDrivesLegalPlay() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "G"));
        state.addToHand(0, "W");
        state.addToHand(0, "R1");
        state.setUpCard("R3");

        new GameEngine(state, TestSupport.quietUI()).playTurn();

        // The chosen color (G) now governs legality against the wild up card.
        assertTrue(GameRules.isLegal("G7", state.getUpCard(), state.getCalledColor()),
                "a green card is legal after green was called");
        assertFalse(GameRules.isLegal("R7", state.getUpCard(), state.getCalledColor()),
                "a red card is not legal after green was called");
    }


    @Test
    void wildDrawFourChoosesColorAndMakesNextPlayerDrawFourAndLoseTurn() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "G"));
        state.addToHand(0, "W4");
        state.addToHand(0, "R1");
        state.setUpCard("R3");

        new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertEquals("G", state.getCalledColor(), "W4 sets the chosen color");
        assertEquals(4, state.getHandSize(1), "victim P1 draws exactly four cards");
        assertEquals(2, state.getCurrentPlayer(), "victim P1 loses the turn; play moves to P2");
    }
}
