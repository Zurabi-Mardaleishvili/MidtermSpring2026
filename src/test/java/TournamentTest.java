import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Verifies the multi-round match: scores accumulate across rounds, the match
// continues until a player reaches the target, and the final winner is the
// overall leader.
public class TournamentTest {

    @Test
    void detectsTargetAndIdentifiesLeader() {
        GameState state = TestSupport.threePlayerState(ScriptedPlayer.plays("P0", 0, "R"));
        state.addToScore(0, 120);
        state.addToScore(1, 510);
        state.addToScore(2, 90);

        assertTrue(state.anyReachedTarget(500), "P1 has reached the 500 target");
        assertFalse(state.anyReachedTarget(600), "nobody has reached 600 yet");
        assertEquals(1, state.getLeader(), "P1 is the leader");
    }

    @Test
    void playsMultipleRoundsUntilTargetReached() {
        // Two deterministic bots play full rounds until someone reaches the target.
        GameState state = new GameState(new Random(42));
        state.addPlayer(new BotPlayer("A"));
        state.addPlayer(new BotPlayer("B"));
        ConsoleUI ui = TestSupport.quietUI();
        Tournament tournament = new Tournament(new GameEngine(state, ui), state, ui);

        int champion = tournament.playToTarget(50);

        assertTrue(state.anyReachedTarget(50), "the match continues until the target is reached");
        assertEquals(state.getLeader(), champion, "the champion is the final leader");
        assertTrue(state.getScore(champion) >= 50, "the champion has at least the target score");
        assertFalse(tournament.getOutcomes().isEmpty(), "rounds were played and recorded");
    }

    @Test
    void fixedRoundModePlaysExactlyTheRequestedRounds() {
        GameState state = new GameState(new Random(1));
        state.addPlayer(new BotPlayer("A"));
        state.addPlayer(new BotPlayer("B"));
        state.addPlayer(new BotPlayer("C"));
        ConsoleUI ui = TestSupport.quietUI();
        Tournament tournament = new Tournament(new GameEngine(state, ui), state, ui);

        tournament.playFixedRounds(3);

        assertEquals(3, tournament.getRoundsPlayed(), "exactly three rounds were played");
    }
}
