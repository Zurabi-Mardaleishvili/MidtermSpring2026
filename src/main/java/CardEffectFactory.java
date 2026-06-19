import java.util.HashMap;
import java.util.Map;

//Maps a card to the effect that runs after it is played.
public class CardEffectFactory {
    private final Map<String, CardEffect> effectsByRank = new HashMap<>();

    public CardEffectFactory() {
        effectsByRank.put("SKIP", CardEffect.SKIP);
        effectsByRank.put("REVERSE", CardEffect.REVERSE);
        effectsByRank.put("DRAW_TWO", CardEffect.DRAW_TWO);
        effectsByRank.put("WILD_DRAW_FOUR", CardEffect.DRAW_FOUR);
    }

    public CardEffect effectFor(Card card) {
        return effectsByRank.getOrDefault(card.getRank(), CardEffect.NORMAL);
    }
}
