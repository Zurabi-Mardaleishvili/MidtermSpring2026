import java.util.List;

public class GameEngine {
    private final GameState state;
    private final ConsoleUI ui;
    private final Scorer scorer;
    private final CardEffectFactory effectFactory;

    public GameEngine(GameState state, ConsoleUI ui) {
        this.state = state;
        this.ui = ui;
        this.scorer = new Scorer();
        this.effectFactory = new CardEffectFactory();
    }

    public void playGame() {
        state.resetGame();

        int guard = 0;
        while (guard < 3000) {
            guard++;
            if (playTurn()) {
                return;
            }
        }
        ui.printMessage("Game stopped at safety limit.");
    }


// Plays a single turn for the current player and returns true when that turn
// ended the game (the current player emptied their hand). Exposing one turn
// lets action-card effects be exercised directly without driving a whole game.
    public boolean playTurn() {
        int currentIdx = state.getCurrentPlayer();
        Player player = state.getPlayer(currentIdx);
        String name = player.getName();
        List<String> hand = state.getHand(currentIdx);

        ui.printUpCard(state.getUpCard(), state.getCalledColor());
        ui.printHand(name, hand);

        int chosen = player.chooseCard(hand, state.getUpCard(), state.getCalledColor());

        if (chosen == -1) {
            String drawn = state.drawToHand(currentIdx);
            ui.printDraw(name, drawn);
            if (GameRules.isLegal(drawn, state.getUpCard(), state.getCalledColor())
                    && player.shouldPlayDrawnCard(drawn, state.getUpCard(), state.getCalledColor())) {
                chosen = hand.size() - 1;
            }
        }

        if (chosen < 0) {
            state.nextTurn();
            return false;
        }

        if (chosen >= hand.size()) {
            ui.printPenalty(name, "selected an invalid index");
            state.drawToHand(currentIdx);
            state.nextTurn();
            return false;
        }

        String cardRep = hand.get(chosen);
        if (!GameRules.isLegal(cardRep, state.getUpCard(), state.getCalledColor())) {
            ui.printPenalty(name, "tried illegal card " + cardRep);
            state.drawToHand(currentIdx);
            state.nextTurn();
            return false;
        }

        Card card = new Card(cardRep);
        state.playCard(currentIdx, chosen);
        ui.printPlay(name, cardRep);

        if (card.isWild()) {
            state.setCalledColor(player.callColor(hand));
            ui.printCall(name, state.getCalledColor());
        }

        if (hand.size() == 1) {
            ui.printUno(name);
        }

        if (hand.isEmpty()) {
            int points = scorer.scoreRound(state, currentIdx);
            state.addToScore(currentIdx, points);
            ui.printWin(name, points);
            return true;
        }

        effectFactory.effectFor(card).apply(state, ui);
        return false;
    }
}
