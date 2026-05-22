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

    public String draw() {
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

    // Getters and setters
    public List<Player> getPlayers() { return players; }
    public List<String> getPlayerNames() {
        List<String> names = new ArrayList<>();
        for (Player p : players) names.add(p.getName());
        return names;
    }
    public List<List<String>> getHands() { return hands; }
    public String getUpCard() { return upCard; }
    public String getCalledColor() { return calledColor; }
    public void setCalledColor(String color) { this.calledColor = color; }
    public int getCurrentPlayer() { return currentPlayer; }
    public int getDirection() { return direction; }
    public int[] getScores() { return scores; }
    public List<String> getDiscard() { return discard; }
    public List<String> getDeck() { return deck; }
}
