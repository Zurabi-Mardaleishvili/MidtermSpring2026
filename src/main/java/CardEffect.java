public interface CardEffect {
    void apply(GameState state, ConsoleUI ui);

    CardEffect NORMAL = (state, ui) -> state.nextTurn();

    CardEffect SKIP = (state, ui) -> {
        state.nextTurn();
        state.nextTurn();
    };

    CardEffect REVERSE = (state, ui) -> {
        state.reverse();
        if (state.getPlayerCount() == 2) {
            state.nextTurn();
            state.nextTurn();
        } else {
            state.nextTurn();
        }
    };

    CardEffect DRAW_TWO = (state, ui) -> {
        state.nextTurn();
        int victim = state.getCurrentPlayer();
        String name = state.getPlayerName(victim);
        state.drawToHand(victim);
        state.drawToHand(victim);
        ui.printAction(name, "draws two");
        state.nextTurn();
    };

    CardEffect DRAW_FOUR = (state, ui) -> {
        state.nextTurn();
        int victim = state.getCurrentPlayer();
        String name = state.getPlayerName(victim);
        for (int i = 0; i < 4; i++) {
            state.drawToHand(victim);
        }
        ui.printAction(name, "draws four");
        state.nextTurn();
    };
}
