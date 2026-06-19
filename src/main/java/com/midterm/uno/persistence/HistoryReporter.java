package com.midterm.uno.persistence;

import com.midterm.uno.persistence.model.GameSummary;
import com.midterm.uno.persistence.model.HighScore;
import com.midterm.uno.persistence.model.PlayerWinCount;
import com.midterm.uno.persistence.model.ScoreRecord;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.StringJoiner;

// Renders the three required reports (recent games, player win counts, highest
// scores) to a PrintStream. This is the documented "report mode" path
// exposed via the --history CLI flag.
public class HistoryReporter {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final GameHistoryRepository repository;
    private final PrintStream out;

    public HistoryReporter(GameHistoryRepository repository, PrintStream out) {
        this.repository = repository;
        this.out = out;
    }

// Prints all three reports
    public void printAll(int recentLimit, int highScoreLimit) {
        printRecentGames(recentLimit);
        out.println();
        printPlayerWinCounts();
        out.println();
        printHighestScores(highScoreLimit);
    }

    public void printRecentGames(int limit) {
        out.println("=== Recent Games (latest " + limit + ") ===");
        List<GameSummary> games = repository.recentGames(limit);
        if (games.isEmpty()) {
            out.println("  (no games recorded yet)");
            return;
        }
        for (GameSummary g : games) {
            out.printf("  #%d  %s  rounds=%d  winner=%s%n",
                    g.getGameId(),
                    g.getEndedAt() == null ? "?" : TS.format(g.getEndedAt()),
                    g.getTotalRounds(),
                    g.getWinnerName() == null ? "-" : g.getWinnerName());
            StringJoiner scoreLine = new StringJoiner(", ");
            for (ScoreRecord s : repository.scoresForGame(g.getGameId())) {
                scoreLine.add(s.getPlayerName() + " " + s.getTotalScore()
                        + (s.isWinner() ? "*" : ""));
            }
            out.println("       scores: " + scoreLine);
        }
    }

    public void printPlayerWinCounts() {
        out.println("=== Player Win Counts ===");
        List<PlayerWinCount> rows = repository.playerWinCounts();
        if (rows.isEmpty()) {
            out.println("  (no games recorded yet)");
            return;
        }
        for (PlayerWinCount row : rows) {
            out.printf("  %-12s wins=%d  games=%d%n",
                    row.getPlayerName(), row.getWins(), row.getGamesPlayed());
        }
    }

    public void printHighestScores(int limit) {
        out.println("=== Highest Scores (top " + limit + ") ===");
        List<HighScore> rows = repository.highestScores(limit);
        if (rows.isEmpty()) {
            out.println("  (no games recorded yet)");
            return;
        }
        for (HighScore row : rows) {
            out.printf("  %-12s %d  (game #%d, %s)%n",
                    row.getPlayerName(), row.getScore(), row.getGameId(),
                    row.getEndedAt() == null ? "?" : TS.format(row.getEndedAt()));
        }
    }
}
