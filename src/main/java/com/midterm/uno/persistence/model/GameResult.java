package com.midterm.uno.persistence.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// A fully-played game ready to be persisted: who played, when it started and
// ended, the per-round outcomes, the final per-player totals, and the overall
// winner. This is the single value object the repository accepts so that game
// logic never touches mappers, sessions, or SQL.
public record GameResult(
        LocalDateTime startedAt,
        LocalDateTime endedAt,
        Long seed,
        List<String> playerNames,
        List<RoundResult> rounds,
        Map<String, Integer> finalScores,
        String winnerName) {
}
