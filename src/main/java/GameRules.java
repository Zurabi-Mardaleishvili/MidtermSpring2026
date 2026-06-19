public class GameRules {
    public static boolean isLegal(String cardRep, String upRep, String calledColor) {
        Card card = new Card(cardRep);
        Card up = new Card(upRep);
        if (card.isWild()) {
            return true;
        }
        if (card.getColor().equals(up.getColor())) {
            return true;
        }
        if (!calledColor.equals("") && card.getColor().equals(calledColor)) {
            return true;
        }
        if (card.getRank().equals(up.getRank()) && !card.getRank().equals("NUMBER")) {
            return true;
        }
        if (card.getRank().equals("NUMBER") && up.getRank().equals("NUMBER") && card.getNumber() == up.getNumber()) {
            return true;
        }
        return false;
    }
}
