package com.midterm.uno.persistence.model;


// A row in the scores table: a player's final score for one game.
// playerName is not a stored column; it is populated by report joins.
public class ScoreRecord {
    private Long id;
    private Long gameId;
    private Long playerId;
    private int totalScore;
    private boolean winner;
    private String playerName;

    public ScoreRecord() {
    }

    public ScoreRecord(Long gameId, Long playerId, int totalScore, boolean winner) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.totalScore = totalScore;
        this.winner = winner;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public Long getPlayerId() {
        return playerId;
    }

    public void setPlayerId(Long playerId) {
        this.playerId = playerId;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public boolean isWinner() {
        return winner;
    }

    public void setWinner(boolean winner) {
        this.winner = winner;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
}
