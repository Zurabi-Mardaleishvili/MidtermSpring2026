import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Verifies round scoring: the winner (the player who empties their hand) receives
// the sum of the card values still held by everyone else.
public class ScoringTest {

    @Test
    void scorerSumsTheNonWinnerHands() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "R"));
        state.addToHand(1, "Y9");   // 9
        state.addToHand(2, "B+2");  // 20

        assertEquals(29, new Scorer().scoreRound(state, 0),
                "winner P0 scores the value of opponents' remaining cards");
    }

    @Test
    void winningTheRoundAwardsOpponentCardPoints() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "R"));
        state.addToHand(0, "R5");  // P0's only card; playing it wins the round
        state.addToHand(1, "GS");  // 20
        state.addToHand(1, "B7");  // 7
        state.addToHand(2, "W");   // 50
        state.setUpCard("R3");

        boolean over = new GameEngine(state, TestSupport.quietUI()).playTurn();

        assertTrue(over, "emptying the hand ends the round");
        assertEquals(77, state.getScores()[0], "winner scores 20 + 7 + 50");
    }
}
