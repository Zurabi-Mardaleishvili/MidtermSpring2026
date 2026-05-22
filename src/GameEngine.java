import java.util.List;

public class GameEngine {
    private final GameState state;
    private final ConsoleUI ui;

    public GameEngine(GameState state, ConsoleUI ui) {
        this.state = state;
        this.ui = ui;
    }

    public void playGame() {
        state.resetGame();

        int guard = 0;
        while (guard < 3000) {
            guard++;
            int currentIdx = state.getCurrentPlayer();
            Player player = state.getPlayers().get(currentIdx);
            String name = player.getName();
            List<String> hand = state.getHands().get(currentIdx);

            ui.printUpCard(state.getUpCard(), state.getCalledColor());
            ui.printHand(name, hand);

            int chosen = player.chooseCard(hand, state.getUpCard(), state.getCalledColor());

            if (chosen == -1) {
                String drawn = state.draw();
                hand.add(drawn);
                ui.printDraw(name, drawn);
                if (GameRules.isLegal(drawn, state.getUpCard(), state.getCalledColor())) {
                    if (player.shouldPlayDrawnCard(drawn, state.getUpCard(), state.getCalledColor())) {
                        chosen = hand.size() - 1;
                    }
                }
            }

            if (chosen >= 0) {
                if (chosen >= hand.size()) {
                    ui.printPenalty(name, "selected an invalid index");
                    hand.add(state.draw());
                    state.nextTurn();
                    continue;
                }

                String cardRep = hand.get(chosen);
                if (!GameRules.isLegal(cardRep, state.getUpCard(), state.getCalledColor())) {
                    ui.printPenalty(name, "tried illegal card " + cardRep);
                    hand.add(state.draw());
                    state.nextTurn();
                    continue;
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

                if (hand.size() == 0) {
                    int pts = 0;
                    for (int i = 0; i < state.getHands().size(); i++) {
                        if (i != currentIdx) {
                            for (int j = 0; j < state.getHands().get(i).size(); j++) {
                                pts += new Card(state.getHands().get(i).get(j)).getPoints();
                            }
                        }
                    }
                    state.getScores()[currentIdx] += pts;
                    ui.printWin(name, pts);
                    return;
                }

                card.getEffect().apply(state, ui);
            } else {
                state.nextTurn();
            }
        }
        ui.printMessage("Game stopped at safety limit.");
    }
}
