package com.midterm.uno.persistence;

import com.midterm.uno.persistence.mapper.GameMapper;
import com.midterm.uno.persistence.mapper.PlayerMapper;
import com.midterm.uno.persistence.mapper.RoundMapper;
import com.midterm.uno.persistence.mapper.ScoreMapper;
import com.midterm.uno.persistence.mapper.StatsMapper;
import com.midterm.uno.persistence.model.GameRecord;
import com.midterm.uno.persistence.model.GameResult;
import com.midterm.uno.persistence.model.GameSummary;
import com.midterm.uno.persistence.model.HighScore;
import com.midterm.uno.persistence.model.PlayerRecord;
import com.midterm.uno.persistence.model.PlayerWinCount;
import com.midterm.uno.persistence.model.RoundRecord;
import com.midterm.uno.persistence.model.RoundResult;
import com.midterm.uno.persistence.model.ScoreRecord;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


// The single entry point game code uses to persist and query game history.
// All SQL lives in the mappers; this class only orchestrates them inside
// transactions and exposes the report queries. Game logic never sees a
// SqlSession, a mapper, or any SQL.
public class GameHistoryRepository {

    private final SqlSessionFactory sessionFactory;

    public GameHistoryRepository(SqlSessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

//    Convenience constructor using the shared default factory
    public GameHistoryRepository() {
        this(MyBatisSessionFactory.getDefault());
    }

// Persists a completed game and its rounds/scores in one transaction.
// Players are matched by name (created on first appearance) so statistics
// accumulate across games. Returns the generated game id.
    public long saveGame(GameResult result) {
        try (SqlSession session = sessionFactory.openSession()) {
            PlayerMapper players = session.getMapper(PlayerMapper.class);
            GameMapper games = session.getMapper(GameMapper.class);
            RoundMapper rounds = session.getMapper(RoundMapper.class);
            ScoreMapper scores = session.getMapper(ScoreMapper.class);

            Map<String, Long> playerIds = new HashMap<>();
            for (String name : result.playerNames()) {
                playerIds.put(name, findOrCreatePlayer(players, name));
            }

            Long winnerId = result.winnerName() == null ? null : playerIds.get(result.winnerName());

            GameRecord game = new GameRecord();
            game.setStartedAt(result.startedAt());
            game.setEndedAt(result.endedAt());
            game.setTotalRounds(result.rounds().size());
            game.setSeed(result.seed());
            game.setWinnerPlayerId(winnerId);
            games.insert(game);

            for (RoundResult round : result.rounds()) {
                Long roundWinnerId = playerIds.get(round.winnerName());
                rounds.insert(new RoundRecord(
                        game.getId(), round.roundNumber(), roundWinnerId, round.points()));
            }

            for (Map.Entry<String, Integer> entry : result.finalScores().entrySet()) {
                Long playerId = playerIds.get(entry.getKey());
                boolean isWinner = entry.getKey().equals(result.winnerName());
                scores.insert(new ScoreRecord(game.getId(), playerId, entry.getValue(), isWinner));
            }

            session.commit();
            return game.getId();
        }
    }

    private long findOrCreatePlayer(PlayerMapper players, String name) {
        PlayerRecord existing = players.findByName(name);
        if (existing != null) {
            return existing.getId();
        }
        PlayerRecord created = new PlayerRecord(name);
        players.insert(created);
        return created.getId();
    }

    // ---- Report queries ----

// Report 1: most recently finished games first
    public List<GameSummary> recentGames(int limit) {
        try (SqlSession session = sessionFactory.openSession()) {
            return session.getMapper(GameMapper.class).findRecentGames(limit);
        }
    }

// Report 2: win count (and games played) per player
    public List<PlayerWinCount> playerWinCounts() {
        try (SqlSession session = sessionFactory.openSession()) {
            return session.getMapper(StatsMapper.class).winCountsByPlayer();
        }
    }

// Report 3: highest single-game scores
    public List<HighScore> highestScores(int limit) {
        try (SqlSession session = sessionFactory.openSession()) {
            return session.getMapper(StatsMapper.class).highestScores(limit);
        }
    }

// Final per-player scores for one game (used to enrich the recent-games report)
    public List<ScoreRecord> scoresForGame(long gameId) {
        try (SqlSession session = sessionFactory.openSession()) {
            return session.getMapper(ScoreMapper.class).findByGameId(gameId);
        }
    }

    public GameRecord findGame(long gameId) {
        try (SqlSession session = sessionFactory.openSession()) {
            return session.getMapper(GameMapper.class).findById(gameId);
        }
    }

    public List<RoundRecord> roundsForGame(long gameId) {
        try (SqlSession session = sessionFactory.openSession()) {
            return session.getMapper(RoundMapper.class).findByGameId(gameId);
        }
    }
}
