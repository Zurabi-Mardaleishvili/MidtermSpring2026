package com.midterm.uno.persistence;

import com.midterm.uno.persistence.model.GameResult;
import com.midterm.uno.persistence.model.RoundResult;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


// Collects the outcome of a game session as it is played and persists it at the
// end through GameHistoryRepository. This is the seam that keeps the
// GameEngine/Main flow free of persistence concerns: the engine
// just reports rounds, and this recorder turns them into a GameResult.
public class GameRecorder {

    private final GameHistoryRepository repository;

    private LocalDateTime startedAt;
    private Long seed;
    private List<String> playerNames;
    private final List<RoundResult> rounds = new ArrayList<>();
    private int roundCounter;

    public GameRecorder(GameHistoryRepository repository) {
        this.repository = repository;
    }

// Begins a session: stamps the start time and remembers who is playing
    public void startSession(List<String> playerNames, Long seed) {
        this.startedAt = LocalDateTime.now();
        this.seed = seed;
        this.playerNames = new ArrayList<>(playerNames);
        this.rounds.clear();
        this.roundCounter = 0;
    }

// Records one finished round's winner and the points they scored
    public void recordRound(String winnerName, int points) {
        rounds.add(new RoundResult(++roundCounter, winnerName, points));
    }


// Stamps the end time, computes the overall winner (highest accumulated
// score; ties broken by player order), persists the game, and returns the
// generated game id.
    public long finishSession(Map<String, Integer> finalScores) {
        LocalDateTime endedAt = LocalDateTime.now();

        // Preserve player order so the winner tie-break and stored scores are stable.
        Map<String, Integer> orderedScores = new LinkedHashMap<>();
        for (String name : playerNames) {
            orderedScores.put(name, finalScores.getOrDefault(name, 0));
        }

        String winnerName = determineWinner(orderedScores);

        GameResult result = new GameResult(
                startedAt, endedAt, seed,
                new ArrayList<>(playerNames),
                new ArrayList<>(rounds),
                orderedScores,
                winnerName);

        return repository.saveGame(result);
    }

    private String determineWinner(Map<String, Integer> scores) {
        String winner = null;
        int best = Integer.MIN_VALUE;
        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            if (entry.getValue() > best) {
                best = entry.getValue();
                winner = entry.getKey();
            }
        }
        return winner;
    }
}
