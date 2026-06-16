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
        String[] colors = {"R", "Y", "G", "B"};
        for (String c : colors) {
            deck.add(c + "0");
            for (int n = 1; n <= 9; n++) {
                deck.add(c + n);
                deck.add(c + n);
            }
            deck.add(c + "S");
            deck.add(c + "S");
            deck.add(c + "R");
            deck.add(c + "R");
            deck.add(c + "+2");
            deck.add(c + "+2");
        }
        for (int i = 0; i < 4; i++) {
            deck.add("W");
            deck.add("W4");
        }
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

//Sets the active top card. Used by setup and tests to build a known position.
    public void setUpCard(String upCard) { this.upCard = upCard; }
}
