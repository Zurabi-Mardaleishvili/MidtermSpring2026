import java.util.ArrayList;
import java.util.List;

// Owns the composition of a standard UNO deck. Keeping deck construction in one
// place (instead of inline in GameState) gives the "what cards exist" rule a
// clear home and lets the composition be unit-tested without a running game.
public final class Deck {

    // The four card colors used throughout the game.
    public static final String[] COLORS = {"R", "Y", "G", "B"};

    private Deck() {
    }

    // Builds a fresh, unshuffled 108-card UNO deck:
    //   per color: one 0, two each of 1-9, two Skip, two Reverse, two Draw Two
    //   plus four Wild and four Wild Draw Four cards.
    public static List<String> standard() {
        List<String> deck = new ArrayList<>();
        for (String color : COLORS) {
            deck.add(color + "0");
            for (int n = 1; n <= 9; n++) {
                deck.add(color + n);
                deck.add(color + n);
            }
            deck.add(color + "S");
            deck.add(color + "S");
            deck.add(color + "R");
            deck.add(color + "R");
            deck.add(color + "+2");
            deck.add(color + "+2");
        }
        for (int i = 0; i < 4; i++) {
            deck.add("W");
            deck.add("W4");
        }
        return deck;
    }
}
