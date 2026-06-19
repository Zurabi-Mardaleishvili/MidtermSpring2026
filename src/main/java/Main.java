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
        int games = 1;
        boolean human = false;
        long seed = System.currentTimeMillis();

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--bots") && i + 1 < args.length) {
                bots = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--games") && i + 1 < args.length) {
                games = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--human")) {
                human = true;
            } else if (args[i].equals("--quiet")) {
                quiet = true;
            } else if (args[i].equals("--seed") && i + 1 < args.length) {
                seed = Long.parseLong(args[++i]);
            } else if (args[i].equals("--self-test")) {
                selfTest();
                return;
            } else if (args[i].equals("--help")) {
                System.out.println("Usage: scripts/run.sh [--bots N] [--games N] [--human] [--quiet] [--seed N]");
                return;
            }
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

        LOG.info("Session start: " + games + " game(s), " + state.getPlayerCount()
                + " players, seed " + seed);

        for (int g = 1; g <= games; g++) {
            ui.printMessage("\n=== Game " + g + " ===");
            engine.playGame();
        }

        LOG.info("Session end: all " + games + " game(s) complete");
        ui.printFinalScores(state.getPlayerNames(), state.getScores());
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
