package com.midterm.uno.persistence;

import com.midterm.uno.persistence.model.GameRecord;
import com.midterm.uno.persistence.model.GameResult;
import com.midterm.uno.persistence.model.GameSummary;
import com.midterm.uno.persistence.model.HighScore;
import com.midterm.uno.persistence.model.PlayerWinCount;
import com.midterm.uno.persistence.model.RoundRecord;
import com.midterm.uno.persistence.model.RoundResult;
import com.midterm.uno.persistence.model.ScoreRecord;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Repository-level tests against an isolated in-memory H2 database. They exercise
 * the real MyBatis mappers, schema, transactions, and report SQL - no developer
 * machine state required.
 */
class GameHistoryRepositoryTest {

    private GameHistoryRepository repository;

    @BeforeEach
    void setUp() {
        SqlSessionFactory factory = PersistenceTestSupport.inMemoryFactory();
        repository = new GameHistoryRepository(factory);
    }

    @Test
    void savesGameRoundsAndScores() {
        GameResult result = PersistenceTestSupport.game(
                List.of("Alice", "Bob"),
                42L,
                List.of(new RoundResult(1, "Alice", 30),
                        new RoundResult(2, "Bob", 12)));

        long gameId = repository.saveGame(result);

        GameRecord game = repository.findGame(gameId);
        assertNotNull(game, "saved game should be retrievable");
        assertEquals(2, game.getTotalRounds(), "game records both rounds");
        assertEquals(42L, game.getSeed(), "seed is persisted");
        assertNotNull(game.getStartedAt(), "start timestamp is persisted");
        assertNotNull(game.getEndedAt(), "end timestamp is persisted");
        assertNotNull(game.getWinnerPlayerId(), "winner is persisted");

        List<RoundRecord> rounds = repository.roundsForGame(gameId);
        assertEquals(2, rounds.size(), "both rounds stored");
        assertEquals(1, rounds.get(0).getRoundNumber());
        assertEquals(30, rounds.get(0).getPoints());

        List<ScoreRecord> scores = repository.scoresForGame(gameId);
        assertEquals(2, scores.size(), "one score row per player");
        // Ordered by score desc: Alice (30) first and flagged as the winner.
        assertEquals("Alice", scores.get(0).getPlayerName());
        assertEquals(30, scores.get(0).getTotalScore());
        assertTrue(scores.get(0).isWinner(), "Alice is the game winner");
        assertEquals("Bob", scores.get(1).getPlayerName());
        assertTrue(!scores.get(1).isWinner(), "Bob is not the winner");
    }

    @Test
    void recentGamesReportListsNewestFirstWithWinner() {
        repository.saveGame(PersistenceTestSupport.game(
                List.of("Alice", "Bob"), 1L,
                List.of(new RoundResult(1, "Alice", 10))));
        long second = repository.saveGame(PersistenceTestSupport.game(
                List.of("Alice", "Bob"), 2L,
                List.of(new RoundResult(1, "Bob", 25))));

        List<GameSummary> recent = repository.recentGames(10);

        assertEquals(2, recent.size(), "both games appear in the report");
        assertEquals(second, recent.get(0).getGameId(), "newest game is listed first");
        assertEquals("Bob", recent.get(0).getWinnerName(), "winner name is resolved via join");
    }

    @Test
    void winCountReportAggregatesAcrossGames() {
        // Same player names across two games must reuse the same player rows.
        repository.saveGame(PersistenceTestSupport.game(
                List.of("Alice", "Bob"), 1L,
                List.of(new RoundResult(1, "Alice", 40))));
        repository.saveGame(PersistenceTestSupport.game(
                List.of("Alice", "Bob"), 2L,
                List.of(new RoundResult(1, "Alice", 15))));

        List<PlayerWinCount> counts = repository.playerWinCounts();

        PlayerWinCount alice = find(counts, "Alice");
        PlayerWinCount bob = find(counts, "Bob");
        assertEquals(2, alice.getWins(), "Alice won both games");
        assertEquals(2, alice.getGamesPlayed(), "player rows are reused across games");
        assertEquals(0, bob.getWins(), "Bob won no games");
        assertEquals(2, bob.getGamesPlayed(), "Bob still played both games");
    }

    @Test
    void highestScoresReportRanksTopScores() {
        repository.saveGame(PersistenceTestSupport.game(
                List.of("Alice", "Bob"), 1L,
                List.of(new RoundResult(1, "Alice", 40))));
        repository.saveGame(PersistenceTestSupport.game(
                List.of("Carol", "Dave"), 2L,
                List.of(new RoundResult(1, "Carol", 95))));

        List<HighScore> top = repository.highestScores(3);

        assertEquals("Carol", top.get(0).getPlayerName(), "highest score first");
        assertEquals(95, top.get(0).getScore());
        assertEquals("Alice", top.get(1).getPlayerName());
        assertEquals(40, top.get(1).getScore());
    }

    private static PlayerWinCount find(List<PlayerWinCount> counts, String name) {
        return counts.stream()
                .filter(c -> c.getPlayerName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no win-count row for " + name));
    }
}
