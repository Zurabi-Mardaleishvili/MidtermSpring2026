import java.util.Random;
import java.util.Scanner;

// Shared helpers for building deterministic game positions in tests. Hands start
// empty so each test can add exactly the cards it needs, and the up card is set
// explicitly, giving a fully known position with no shuffling involved.
public final class TestSupport {

    private TestSupport() {
    }

    // A 3-player position: the supplied player is P0 (current player, direction
    // forward), followed by two passive scripted opponents.
    public static GameState threePlayerState(Player first) {
        GameState state = new GameState(new Random(0));
        state.addPlayer(first);
        state.addPlayer(new ScriptedPlayer("P1", -1, "R"));
        state.addPlayer(new ScriptedPlayer("P2", -1, "R"));
        return state;
    }

    // A 2-player position for two-player rule variants (e.g. Reverse acts as Skip).
    public static GameState twoPlayerState(Player first) {
        GameState state = new GameState(new Random(0));
        state.addPlayer(first);
        state.addPlayer(new ScriptedPlayer("P1", -1, "R"));
        return state;
    }

    // A ConsoleUI that produces no output and reads from an (unused) stdin.
    public static ConsoleUI quietUI() {
        return new ConsoleUI(true, new Scanner(System.in));
    }
}
