import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameState {
    private final List<Player> players = new ArrayList<>();
    private final List<List<String>> hands = new ArrayList<>();
    private final List<String> deck = new ArrayList<>();
    private final List<String> discard = new ArrayList<>();
    private final int[] scores = new int[10];
    private int currentPlayer = 0;
    private int direction = 1;
    private String upCard = "";
    private String calledColor = "";
    private final Random random;

    public GameState(Random random) {
        this.random = random;
    }

    public void addPlayer(Player player) {
        players.add(player);
        hands.add(new ArrayList<>());
    }

    public void clearPlayers() {
        players.clear();
        hands.clear();
    }

    public void resetGame() {
        deck.clear();
        discard.clear();
        for (List<String> hand : hands) {
            hand.clear();
        }
        initializeDeck();
        Collections.shuffle(deck, random);

        for (int i = 0; i < players.size(); i++) {
            for (int j = 0; j < 7; j++) {
                hands.get(i).add(draw());
            }
        }

        upCard = draw();
        while (new Card(upCard).isWild()) {
            discard.add(upCard);
            upCard = draw();
        }
        calledColor = "";
        direction = 1;
        currentPlayer = random.nextInt(players.size());
    }

    private void initializeDeck() {
        deck.addAll(Deck.standard());
    }

    private String draw() {
        if (deck.isEmpty()) {
            deck.addAll(discard);
            discard.clear();
            Collections.shuffle(deck, random);
        }
        if (deck.isEmpty()) {
            return "W";
        }
        return deck.remove(0);
    }

//Draws a card from the deck into a player's hand and returns the drawn card.
    public String drawToHand(int playerIndex) {
        String card = draw();
        addToHand(playerIndex, card);
        return card;
    }

//Adds a known card to a player's hand. Used for dealing and for test setup.
    public void addToHand(int playerIndex, String card) {
        hands.get(playerIndex).add(card);
    }

    public void playCard(int playerIndex, int cardIndex) {
        List<String> hand = hands.get(playerIndex);
        String card = hand.remove(cardIndex);
        discard.add(upCard);
        upCard = card;
        calledColor = "";
    }

    public void nextTurn() {
        currentPlayer += direction;
        if (currentPlayer >= players.size()) {
            currentPlayer = 0;
        }
        if (currentPlayer < 0) {
            currentPlayer = players.size() - 1;
        }
    }

    public void reverse() {
        direction *= -1;
    }

    public void addToScore(int playerIndex, int points) {
        scores[playerIndex] += points;
    }

    // Read-only accessors. Collections are not handed out directly so callers
    // cannot mutate game state behind the back of GameState.
    public int getPlayerCount() { return players.size(); }
    public Player getPlayer(int index) { return players.get(index); }
    public String getPlayerName(int index) { return players.get(index).getName(); }
    public List<String> getPlayerNames() {
        List<String> names = new ArrayList<>();
        for (Player p : players) names.add(p.getName());
        return names;
    }
    public List<String> getHand(int index) { return Collections.unmodifiableList(hands.get(index)); }
    public int getHandSize(int index) { return hands.get(index).size(); }
    public String getUpCard() { return upCard; }
    public String getCalledColor() { return calledColor; }
    public void setCalledColor(String color) { this.calledColor = color; }
    public int getCurrentPlayer() { return currentPlayer; }
    public int getDirection() { return direction; }
    public int[] getScores() { return scores.clone(); }
    public int getScore(int index) { return scores[index]; }

    // One-card ("UNO") state detection: true when the player holds exactly one
    // card. Used by the engine to know when a UNO call is required.
    public boolean isAtUno(int index) { return hands.get(index).size() == 1; }

    // Multi-round support: has any player reached the target score, and who is
    // currently leading. getLeader() breaks ties toward the lowest index.
    public boolean anyReachedTarget(int target) {
        for (int i = 0; i < players.size(); i++) {
            if (scores[i] >= target) {
                return true;
            }
        }
        return false;
    }

    public int getLeader() {
        int leader = 0;
        for (int i = 1; i < players.size(); i++) {
            if (scores[i] > scores[leader]) {
                leader = i;
            }
        }
        return leader;
    }

//Sets the active top card. Used by setup and tests to build a known position.
    public void setUpCard(String upCard) { this.upCard = upCard; }
}
