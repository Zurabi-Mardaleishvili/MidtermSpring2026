import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;


// Central java.util.logging setup for the UNO game.
// Logs are written to an uno.log file in the working directory)
// so they never clutter the player-facing CLI output, which stays on stdout.
// Only game-relative data is logged (player names, card codes, events). no
// machine-specific paths or sensitive local data are recorded.
public final class GameLog {
    private static final String LOGGER_NAME = "uno";
    private static boolean configured = false;

    private GameLog() {
    }

    //Returns the shared UNO logger, configuring handlers on first use.
    public static synchronized Logger get() {
        if (!configured) {
            configure(System.getProperty("uno.log.file", "uno.log"),
                      System.getProperty("uno.log.level", "INFO"));
            configured = true;
        }
        return Logger.getLogger(LOGGER_NAME);
    }

// Reconfigures the logger with explicit file and level. Can be called
// multiple times; existing handlers are replaced.
    public static synchronized void configure(String fileName, String levelName) {
        Logger logger = Logger.getLogger(LOGGER_NAME);
        // Keep logs out of the player's terminal
        logger.setUseParentHandlers(false);

        Level level = parseLevel(levelName);
        logger.setLevel(level);

        // Avoid stacking duplicate handlers if reconfigured.
        for (Handler existing : logger.getHandlers()) {
            logger.removeHandler(existing);
        }

        try {
            FileHandler fileHandler = new FileHandler(fileName, true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(level);
            logger.addHandler(fileHandler);
        } catch (IOException e) {
            // If the file cannot be opened, keep the game playable and fall
            // back to the default handlers rather than crashing.
            logger.setUseParentHandlers(true);
            logger.warning("Could not open log file '" + fileName + "': " + e.getMessage());
        }
        configured = true;
    }

    private static Level parseLevel(String value) {
        try {
            return Level.parse(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return Level.INFO;
        }
    }
}
