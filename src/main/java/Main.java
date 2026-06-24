import com.midterm.uno.persistence.GameHistoryRepository;
import com.midterm.uno.persistence.GameRecorder;
import com.midterm.uno.persistence.HistoryReporter;
import com.midterm.uno.persistence.MyBatisSessionFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOG = GameLog.get();

    static GameState state;
    static ConsoleUI ui;
    static boolean quiet = false;
    static Random random = new Random();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int bots = 3;
        int games = 0;        // 0 means: play rounds until the target score is reached
        int target = 500;     // multi-round match target (classic UNO target)
        boolean human = false;
        boolean persist = true;
        boolean history = false;
        long seed = System.currentTimeMillis();
        String logFile = null;
        String logLevel = null;

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--bots") && i + 1 < args.length) {
                bots = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--games") && i + 1 < args.length) {
                games = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--target") && i + 1 < args.length) {
                target = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--human")) {
                human = true;
            } else if (args[i].equals("--quiet")) {
                quiet = true;
            } else if (args[i].equals("--seed") && i + 1 < args.length) {
                seed = Long.parseLong(args[++i]);
            } else if (args[i].equals("--log-file") && i + 1 < args.length) {
                logFile = args[++i];
            } else if (args[i].equals("--log-level") && i + 1 < args.length) {
                logLevel = args[++i];
            } else if (args[i].equals("--no-persist")) {
                persist = false;
            } else if (args[i].equals("--history") || args[i].equals("--stats")) {
                history = true;
            } else if (args[i].equals("--self-test")) {
                selfTest();
                return;
            } else if (args[i].equals("--help")) {
                printHelp();
                return;
            }
        }

        if (logFile != null || logLevel != null) {
            GameLog.configure(
                logFile != null ? logFile : System.getProperty("uno.log.file", "uno.log"),
                logLevel != null ? logLevel : System.getProperty("uno.log.level", "INFO")
            );
        }

        // Report mode: print game history/statistics and exit without playing.
        if (history) {
            printHistory();
            MyBatisSessionFactory.shutdown();
            return;
        }

        random = new Random(seed);
        state = new GameState(random);
        ui = new ConsoleUI(quiet, scanner);
        GameEngine engine = new GameEngine(state, ui);
        GameSetup setup = new GameSetup(state, ui);
        setup.setupPlayers(bots, human);

        if (!setup.isValid()) {
            System.out.println("UNO needs 2 to 4 players.");
            return;
        }

        boolean toTarget = games <= 0;
        LOG.info("Session start: " + (toTarget ? "match to " + target + " points" : games + " round(s)")
                + ", " + state.getPlayerCount() + " players, seed " + seed);

        GameRecorder recorder = persist ? startRecorder(seed) : null;

        Tournament tournament = new Tournament(engine, state, ui);
        if (toTarget) {
            int champion = tournament.playToTarget(target);
            ui.printChampion(state.getPlayerName(champion), state.getScore(champion), target);
        } else {
            tournament.playFixedRounds(games);
        }

        // Persist each round after play so the engine/tournament never depend on
        // the database. A persistence failure here cannot affect gameplay.
        if (recorder != null) {
            for (RoundOutcome outcome : tournament.getOutcomes()) {
                recorder.recordRound(state.getPlayerName(outcome.winnerIndex()), outcome.points());
            }
        }

        LOG.info("Session end: match complete");
        ui.printFinalScores(state.getPlayerNames(), state.getScores());

        if (recorder != null) {
            saveSession(recorder);
        }

        MyBatisSessionFactory.shutdown();
    }

    // Builds the recorder and starts a session. Persistence failures never stop
    // gameplay; they are logged and recording is silently disabled.
    static GameRecorder startRecorder(long seed) {
        try {
            GameHistoryRepository repository =
                    new GameHistoryRepository(MyBatisSessionFactory.getDefault());
            GameRecorder recorder = new GameRecorder(repository);
            recorder.startSession(state.getPlayerNames(), seed);
            return recorder;
        } catch (Exception e) {
            LOG.warning("Persistence disabled (could not initialize database): " + e.getMessage());
            return null;
        }
    }

    static void saveSession(GameRecorder recorder) {
        try {
            List<String> names = state.getPlayerNames();
            int[] scores = state.getScores();
            Map<String, Integer> finalScores = new LinkedHashMap<>();
            for (int i = 0; i < names.size(); i++) {
                finalScores.put(names.get(i), scores[i]);
            }
            long gameId = recorder.finishSession(finalScores);
            LOG.info("Saved game history: game #" + gameId);
            ui.printMessage("\nSaved to history as game #" + gameId
                    + " (run with --history to view statistics).");
        } catch (Exception e) {
            LOG.warning("Could not save game history: " + e.getMessage());
            System.out.println("Warning: game history could not be saved: " + e.getMessage());
        }
    }

    static void printHistory() {
        try {
            GameHistoryRepository repository =
                    new GameHistoryRepository(MyBatisSessionFactory.getDefault());
            new HistoryReporter(repository, System.out).printAll(10, 10);
        } catch (Exception e) {
            LOG.warning("Could not read game history: " + e.getMessage());
            System.out.println("Could not read game history: " + e.getMessage());
        }
    }

    static void printHelp() {
        System.out.println("Usage: java -jar target/uno-cli.jar [--bots N] [--target N] [--games N] [--human]");
        System.out.println("                                   [--quiet] [--seed N] [--no-persist] [--history]");
        System.out.println("                                   [--log-file FILE] [--log-level LEVEL] [--self-test]");
        System.out.println();
        System.out.println("  --bots N          number of bot players (default 3)");
        System.out.println("  --target N        play rounds until a player reaches N points (default 500)");
        System.out.println("  --games N         instead play exactly N rounds (overrides --target)");
        System.out.println("  --human           add an interactive human player");
        System.out.println("  --quiet           suppress per-turn output");
        System.out.println("  --seed N          fixed RNG seed for reproducible games");
        System.out.println("  --no-persist      do not save this session to the history database");
        System.out.println("  --history         print game history and statistics, then exit");
        System.out.println("  --log-file FILE   redirect logs to FILE (default: uno.log)");
        System.out.println("  --log-level LEVEL set log level (e.g. FINE, INFO, WARNING)");
        System.out.println("  --self-test       run quick built-in checks and exit");
    }



    static void selfTest() {
        state = new GameState(new Random(12345));
        int passed = 0;
        if (new Card("R5").getColor().equals("R")) passed++; else fail("color R5");
        if (new Card("G+2").getRank().equals("DRAW_TWO")) passed++; else fail("rank +2");
        if (new Card("W4").getPoints() == 50) passed++; else fail("wild points");
        if (GameRules.isLegal("R2", "R9", "")) passed++; else fail("same color");
        if (GameRules.isLegal("G9", "R9", "")) passed++; else fail("same number");
        if (GameRules.isLegal("B3", "W", "B")) passed++; else fail("called color");
        if (!GameRules.isLegal("B3", "R9", "")) passed++; else fail("illegal mismatch");

        System.out.println("Passed 7 basic characterization checks.");
    }

    static void fail(String name) {
        throw new RuntimeException("Failed: " + name);
    }
}
