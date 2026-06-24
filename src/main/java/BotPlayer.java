import java.util.List;

public class BotPlayer implements Player {
    private final String name;

    public BotPlayer(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isHuman() {
        return false;
    }

    @Override
    public int chooseCard(List<String> hand, String upCard, String calledColor) {
        for (int i = 0; i < hand.size(); i++) {
            Card card = new Card(hand.get(i));
            if (GameRules.isLegal(card.getRepresentation(), upCard, calledColor)) {
                if (card.getRank().equals("DRAW_TWO")) {
                    return i;
                }
            }
        }
        for (int i = 0; i < hand.size(); i++) {
            Card card = new Card(hand.get(i));
            if (GameRules.isLegal(card.getRepresentation(), upCard, calledColor)) {
                if (card.getRank().equals("SKIP")) {
                    return i;
                }
            }
        }
        for (int i = 0; i < hand.size(); i++) {
            Card card = new Card(hand.get(i));
            if (GameRules.isLegal(card.getRepresentation(), upCard, calledColor)) {
                if (card.getRank().equals("NUMBER")) {
                    return i;
                }
            }
        }
        for (int i = 0; i < hand.size(); i++) {
            Card card = new Card(hand.get(i));
            if (card.isWild() && GameRules.isLegal(card.getRepresentation(), upCard, calledColor)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public String callColor(List<String> hand) {
        int r = 0, y = 0, g = 0, b = 0;
        for (String cardRep : hand) {
            String c = new Card(cardRep).getColor();
            if (c.equals("R")) r++;
            else if (c.equals("Y")) y++;
            else if (c.equals("G")) g++;
            else if (c.equals("B")) b++;
        }
        if (r >= y && r >= g && r >= b) return "R";
        else if (y >= r && y >= g && y >= b) return "Y";
        else if (g >= r && g >= y && g >= b) return "G";
        else return "B";
    }

    @Override
    public boolean shouldPlayDrawnCard(String drawnCard, String upCard, String calledColor) {
        return true; // Bots always play if legal (as per rules/existing behavior)
    }

    @Override
    public boolean callUno() {
        return true; // Bots are diligent and always remember to call UNO.
    }
}
