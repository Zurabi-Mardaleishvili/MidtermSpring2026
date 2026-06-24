import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Verifies the standard deck has exactly the right cards: four colors, the
// numbered cards, two of each action card per color, and the wild cards, for a
// total of 108 cards.
public class DeckCompositionTest {

    private final List<String> deck = Deck.standard();

    private long count(String card) {
        return deck.stream().filter(c -> c.equals(card)).count();
    }

    @Test
    void hasOneHundredEightCards() {
        assertEquals(108, deck.size());
    }

    @Test
    void hasFourColors() {
        Map<String, Integer> colors = new HashMap<>();
        for (String c : deck) {
            String color = new Card(c).getColor();
            if (!color.isEmpty()) {
                colors.merge(color, 1, Integer::sum);
            }
        }
        assertEquals(4, colors.size(), "exactly four colors");
        // 25 colored cards per color (1 zero + 18 numbers + 6 action cards).
        for (String color : Deck.COLORS) {
            assertEquals(25, colors.get(color), color + " should have 25 cards");
        }
    }

    @Test
    void hasCorrectNumberedCards() {
        for (String color : Deck.COLORS) {
            assertEquals(1, count(color + "0"), color + "0 should appear once");
            for (int n = 1; n <= 9; n++) {
                assertEquals(2, count(color + n), color + n + " should appear twice");
            }
        }
    }

    @Test
    void hasTwoOfEachActionCardPerColor() {
        for (String color : Deck.COLORS) {
            assertEquals(2, count(color + "S"), "two Skips per color");
            assertEquals(2, count(color + "R"), "two Reverses per color");
            assertEquals(2, count(color + "+2"), "two Draw Twos per color");
        }
    }

    @Test
    void hasFourWildAndFourWildDrawFour() {
        assertEquals(4, count("W"), "four Wild cards");
        assertEquals(4, count("W4"), "four Wild Draw Four cards");
    }
}
