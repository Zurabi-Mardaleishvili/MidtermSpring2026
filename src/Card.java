public class Card {
    private final String representation;

    public Card(String representation) {
        this.representation = representation;
    }

    public String getRepresentation() {
        return representation;
    }

    public String getColor() {
        if (representation.startsWith("R")) return "R";
        if (representation.startsWith("Y")) return "Y";
        if (representation.startsWith("G")) return "G";
        if (representation.startsWith("B")) return "B";
        return "";
    }

    public String getRank() {
        if (representation.equals("W")) return "WILD";
        if (representation.equals("W4")) return "WILD_DRAW_FOUR";
        if (representation.endsWith("S")) return "SKIP";
        if (representation.endsWith("R")) return "REVERSE";
        if (representation.endsWith("+2")) return "DRAW_TWO";
        return "NUMBER";
    }

    public int getNumber() {
        if (getRank().equals("NUMBER")) {
            return Integer.parseInt(representation.substring(1));
        }
        return -1;
    }

    public int getPoints() {
        String r = getRank();
        if (r.equals("NUMBER")) return getNumber();
        if (r.equals("SKIP") || r.equals("REVERSE") || r.equals("DRAW_TWO")) return 20;
        if (r.equals("WILD") || r.equals("WILD_DRAW_FOUR")) return 50;
        return 0;
    }

    public boolean isWild() {
        return representation.startsWith("W");
    }

    public CardEffect getEffect() {
        String rank = getRank();
        switch (rank) {
            case "SKIP": return CardEffect.SKIP;
            case "REVERSE": return CardEffect.REVERSE;
            case "DRAW_TWO": return CardEffect.DRAW_TWO;
            case "WILD_DRAW_FOUR": return CardEffect.DRAW_FOUR;
            default: return CardEffect.NORMAL;
        }
    }

    @Override
    public String toString() {
        return representation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Card card = (Card) o;
        return representation.equals(card.representation);
    }

    @Override
    public int hashCode() {
        return representation.hashCode();
    }
}
