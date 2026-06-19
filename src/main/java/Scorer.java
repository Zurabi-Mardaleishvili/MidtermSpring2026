//Computes the points awarded to the player who emptied their hand.
public class Scorer {
    public int scoreRound(GameState state, int winnerIndex) {
        int points = 0;
        for (int i = 0; i < state.getPlayerCount(); i++) {
            if (i == winnerIndex) {
                continue;
            }
            for (String cardRep : state.getHand(i)) {
                points += new Card(cardRep).getPoints();
            }
        }
        return points;
    }
}
