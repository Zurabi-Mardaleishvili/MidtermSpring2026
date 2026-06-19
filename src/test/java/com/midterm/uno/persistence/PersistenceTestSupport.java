package com.midterm.uno.persistence;

import com.midterm.uno.persistence.model.GameResult;
import com.midterm.uno.persistence.model.RoundResult;
import org.apache.ibatis.session.SqlSessionFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Shared helpers for persistence tests. Each test gets its own isolated H2
 * in-memory database (a unique URL), so tests never touch the developer's real
 * ./data file database and never interfere with each other.
 */
final class PersistenceTestSupport {

    private PersistenceTestSupport() {
    }

    /** A fresh session factory backed by a private in-memory H2 database. */
    static SqlSessionFactory inMemoryFactory() {
        java.util.Properties overrides = new java.util.Properties();
        overrides.setProperty("db.url",
                "jdbc:h2:mem:uno_test_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        return MyBatisSessionFactory.create(overrides);
    }

    /** Builds a GameResult for the given players and (winner -> points) rounds. */
    static GameResult game(List<String> players, Long seed, List<RoundResult> rounds) {
        Map<String, Integer> finalScores = new LinkedHashMap<>();
        for (String p : players) {
            finalScores.put(p, 0);
        }
        for (RoundResult r : rounds) {
            finalScores.merge(r.winnerName(), r.points(), Integer::sum);
        }

        String winner = null;
        int best = Integer.MIN_VALUE;
        for (Map.Entry<String, Integer> e : finalScores.entrySet()) {
            if (e.getValue() > best) {
                best = e.getValue();
                winner = e.getKey();
            }
        }

        return new GameResult(
                LocalDateTime.now().minusMinutes(5),
                LocalDateTime.now(),
                seed,
                new ArrayList<>(players),
                new ArrayList<>(rounds),
                finalScores,
                winner);
    }
}
