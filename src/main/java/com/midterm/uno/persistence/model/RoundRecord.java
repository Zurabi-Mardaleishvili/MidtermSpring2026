package com.midterm.uno.persistence.model;

// A row in the rounds table: a single round's winner and points
public class RoundRecord {
    private Long id;
    private Long gameId;
    private int roundNumber;
    private Long winnerPlayerId;
    private int points;

    public RoundRecord() {
    }

    public RoundRecord(Long gameId, int roundNumber, Long winnerPlayerId, int points) {
        this.gameId = gameId;
        this.roundNumber = roundNumber;
        this.winnerPlayerId = winnerPlayerId;
        this.points = points;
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

    public int getRoundNumber() {
        return roundNumber;
    }

    public void setRoundNumber(int roundNumber) {
        this.roundNumber = roundNumber;
    }

    public Long getWinnerPlayerId() {
        return winnerPlayerId;
    }

    public void setWinnerPlayerId(Long winnerPlayerId) {
        this.winnerPlayerId = winnerPlayerId;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }
}
