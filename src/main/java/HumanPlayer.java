import java.util.List;

public class HumanPlayer implements Player {
    private final String name;
    private final ConsoleUI ui;

    public HumanPlayer(String name, ConsoleUI ui) {
        this.name = name;
        this.ui = ui;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isHuman() {
        return true;
    }

    @Override
    public int chooseCard(List<String> hand, String upCard, String calledColor) {
        return ui.askCard(hand, upCard, calledColor);
    }

    @Override
    public String callColor(List<String> hand) {
        return ui.askColor();
    }

    @Override
    public boolean shouldPlayDrawnCard(String drawnCard, String upCard, String calledColor) {
        return ui.askPlayDrawn(drawnCard);
    }

    @Override
    public boolean callUno() {
        return ui.askUno();
    }
}
