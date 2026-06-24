import java.util.List;
import java.util.logging.Logger;

public class GameEngine {
    private static final Logger LOG = GameLog.get();

    private final GameState state;
    private final ConsoleUI ui;
    private final Scorer scorer;
    private final CardEffectFactory effectFactory;

    // Set when a round is won so playGame() can report it to the caller for
    // persistence. Null until a player empties their hand.
    private RoundOutcome lastOutcome;

    public GameEngine(GameState state, ConsoleUI ui) {
        this.state = state;
        this.ui = ui;
        this.scorer = new Scorer();
        this.effectFactory = new CardEffectFactory();
    }

// Plays one full round and returns its outcome (winner index and points),
// or null if the safety limit was hit before anyone won.
    public RoundOutcome playGame() {
        state.resetGame();
        lastOutcome = null;
        LOG.info("Game start: " + state.getPlayerCount() + " players, up card "
                + state.getUpCard() + ", first turn " + state.getPlayerName(state.getCurrentPlayer()));

        int guard = 0;
        while (guard < 3000) {
            guard++;
            if (playTurn()) {
                return lastOutcome;
            }
        }
        LOG.warning("Game end: stopped at safety limit after " + guard + " turns");
        ui.printMessage("Game stopped at safety limit.");
        return null;
    }


// Plays a single turn for the current player and returns true when that turn
// ended the game (the current player emptied their hand). Exposing one turn
// lets action-card effects be exercised directly without driving a whole game.
    public boolean playTurn() {
        int currentIdx = state.getCurrentPlayer();
        Player player = state.getPlayer(currentIdx);
        String name = player.getName();
        List<String> hand = state.getHand(currentIdx);

        LOG.info("Player turn: " + name + " (hand size " + hand.size()
                + ", up card " + state.getUpCard() + ")");

        ui.printUpCard(state.getUpCard(), state.getCalledColor());
        ui.printHand(name, hand);

        int chosen = player.chooseCard(hand, state.getUpCard(), state.getCalledColor());

        if (chosen == -1) {
            String drawn = state.drawToHand(currentIdx);
            LOG.info("Card drawn: " + name + " drew " + drawn);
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
            LOG.warning("Invalid input: " + name + " selected out-of-range index " + chosen
                    + " (hand size " + hand.size() + ")");
            ui.printPenalty(name, "selected an invalid index");
            state.drawToHand(currentIdx);
            state.nextTurn();
            return false;
        }

        String cardRep = hand.get(chosen);
        if (!GameRules.isLegal(cardRep, state.getUpCard(), state.getCalledColor())) {
            LOG.warning("Invalid input: " + name + " tried illegal card " + cardRep
                    + " on up card " + state.getUpCard()
                    + (state.getCalledColor().isEmpty() ? "" : " called " + state.getCalledColor()));
            ui.printPenalty(name, "tried illegal card " + cardRep);
            state.drawToHand(currentIdx);
            state.nextTurn();
            return false;
        }

        Card card = new Card(cardRep);
        state.playCard(currentIdx, chosen);
        LOG.info("Card played: " + name + " played " + cardRep);
        ui.printPlay(name, cardRep);

        if (card.isWild()) {
            state.setCalledColor(player.callColor(hand));
            LOG.info("Card played: " + name + " called color " + state.getCalledColor());
            ui.printCall(name, state.getCalledColor());
        }

        if (hand.isEmpty()) {
            int points = scorer.scoreRound(state, currentIdx);
            state.addToScore(currentIdx, points);
            lastOutcome = new RoundOutcome(currentIdx, points);
            LOG.info("Round end: " + name + " won the round and scored " + points + " points");
            ui.printWin(name, points);
            return true;
        }

        if (state.isAtUno(currentIdx)) {
            handleUnoCall(player, name, currentIdx);
        }

        effectFactory.effectFor(card).apply(state, ui);
        return false;
    }

    // Enforces the UNO call. A play that leaves the player holding exactly one
    // card requires them to declare "UNO". If they fail to, they are caught and
    // draw two penalty cards before play continues. The check runs immediately
    // after the play that creates the one-card state; that timing rule is
    // documented in docs/rules-supported.md.
    private void handleUnoCall(Player player, String name, int playerIndex) {
        if (player.callUno()) {
            LOG.info("UNO called: " + name);
            ui.printUno(name);
        } else {
            state.drawToHand(playerIndex);
            state.drawToHand(playerIndex);
            LOG.info("UNO penalty: " + name + " missed the UNO call and drew 2 cards");
            ui.printUnoPenalty(name);
        }
    }
}
