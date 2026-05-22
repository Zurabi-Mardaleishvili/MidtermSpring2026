public class GameSetup {
    private final GameState state;
    private final ConsoleUI ui;

    public GameSetup(GameState state, ConsoleUI ui) {
        this.state = state;
        this.ui = ui;
    }

    public void setupPlayers(int bots, boolean human) {
        state.clearPlayers();
        if (human) {
            state.addPlayer(new HumanPlayer("You", ui));
        }
        for (int i = 1; i <= bots; i++) {
            state.addPlayer(new BotPlayer("Bot" + i));
        }
    }

    public boolean isValid() {
        int count = state.getPlayers().size();
        return count >= 2 && count <= 4;
    }
}
