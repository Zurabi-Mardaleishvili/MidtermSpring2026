import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

// Drives a multi-round UNO match. A single GameEngine.playGame() call plays one
// round; a match repeats rounds, accumulating scores in GameState, until a
// player reaches the target score (or a fixed number of rounds is requested).
//
// This loop is deliberately free of console input so it can be unit-tested: it
// only talks to GameEngine, GameState, and the (quiet-capable) ConsoleUI. The
// per-round outcomes are kept so a caller such as Main can persist them without
// the tournament needing to know about the database.
public class Tournament {
    private static final Logger LOG = GameLog.get();

    // Safety bound so a pathological run can never loop forever.
    private static final int MAX_ROUNDS = 2000;

    private final GameEngine engine;
    private final GameState state;
    private final ConsoleUI ui;
    private final List<RoundOutcome> outcomes = new ArrayList<>();
    private int roundsPlayed = 0;

    public Tournament(GameEngine engine, GameState state, ConsoleUI ui) {
        this.engine = engine;
        this.state = state;
        this.ui = ui;
    }

    // Plays one round, reports the running standings, and records the outcome.
    // A round that hits the engine safety limit produces no outcome (null) but
    // still counts as played.
    public RoundOutcome playRound(int roundNumber) {
        ui.printMessage("\n=== Round " + roundNumber + " ===");
        RoundOutcome outcome = engine.playGame();
        roundsPlayed++;
        if (outcome != null) {
            outcomes.add(outcome);
        }
        ui.printRoundScores(state.getPlayerNames(), state.getScores());
        return outcome;
    }

    // Plays rounds until a player reaches the target score, then returns the
    // index of the final winner (the highest scorer).
    public int playToTarget(int target) {
        int round = 0;
        while (!state.anyReachedTarget(target) && round < MAX_ROUNDS) {
            round++;
            playRound(round);
        }
        int winner = state.getLeader();
        LOG.info("Match end: " + state.getPlayerName(winner) + " won with "
                + state.getScore(winner) + " points after " + round + " round(s)");
        return winner;
    }

    // Plays exactly the requested number of rounds (a fixed-length session) and
    // returns the index of the leader at the end.
    public int playFixedRounds(int rounds) {
        for (int g = 1; g <= rounds; g++) {
            playRound(g);
        }
        return state.getLeader();
    }

    // Per-round outcomes in play order, for persistence or inspection. Excludes
    // any round that ended without a winner (engine safety limit).
    public List<RoundOutcome> getOutcomes() {
        return outcomes;
    }

    // Total rounds played, including any degenerate round that produced no winner.
    public int getRoundsPlayed() {
        return roundsPlayed;
    }
}
