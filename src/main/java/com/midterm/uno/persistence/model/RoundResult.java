package com.midterm.uno.persistence.model;

// Immutable description of one finished round, collected by the game flow and
// handed to the persistence layer. Identifies the winner by name; the layer
// resolves the name to a player id when saving.
public record RoundResult(int roundNumber, String winnerName, int points) {
}
