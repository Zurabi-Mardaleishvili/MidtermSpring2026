public interface CardEffect {
    void apply(GameState state, ConsoleUI ui);

    CardEffect NORMAL = (state, ui) -> state.nextTurn();

    CardEffect SKIP = (state, ui) -> {
        state.nextTurn();
        state.nextTurn();
    };

    CardEffect REVERSE = (state, ui) -> {
        state.reverse();
        if (state.getPlayers().size() == 2) {
            state.nextTurn();
            state.nextTurn();
        } else {
            state.nextTurn();
        }
    };

    CardEffect DRAW_TWO = (state, ui) -> {
        state.nextTurn();
        int victim = state.getCurrentPlayer();
        String name = state.getPlayers().get(victim).getName();
        state.getHands().get(victim).add(state.draw());
        state.getHands().get(victim).add(state.draw());
        ui.printAction(name, "draws two");
        state.nextTurn();
    };

    CardEffect DRAW_FOUR = (state, ui) -> {
        state.nextTurn();
        int victim = state.getCurrentPlayer();
        String name = state.getPlayers().get(victim).getName();
        for (int i = 0; i < 4; i++) {
            state.getHands().get(victim).add(state.draw());
        }
        ui.printAction(name, "draws four");
        state.nextTurn();
    };
}
