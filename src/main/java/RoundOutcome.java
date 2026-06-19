
// Result of a single round played by GameEngine.playGame(): which player
// (by index) emptied their hand and how many points they scored. Lets the caller
// (Main) record the round for persistence without the engine knowing about the
// database.
public record RoundOutcome(int winnerIndex, int points) {
}
