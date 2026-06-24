import java.util.List;

// A deterministic Player for tests: every decision is fixed in advance so a
// single engine turn (or a whole game) plays out the same way every time.
// Factory methods name the common scenarios used across the test suite.
public class ScriptedPlayer implements Player {
    private final String name;
    private final int choice;          // card index to play, or -1 to draw
    private final String colorToCall;  // color returned for wild cards
    private final boolean playDrawn;   // play a freshly drawn card if legal?
    private final boolean callsUno;    // declare UNO when down to one card?

    public ScriptedPlayer(String name, int choice, String colorToCall) {
        this(name, choice, colorToCall, false, true);
    }

    public ScriptedPlayer(String name, int choice, String colorToCall,
                          boolean playDrawn, boolean callsUno) {
        this.name = name;
        this.choice = choice;
        this.colorToCall = colorToCall;
        this.playDrawn = playDrawn;
        this.callsUno = callsUno;
    }


    // Plays the card at the given index, calling the given color for wilds.
    public static ScriptedPlayer plays(String name, int index, String color) {
        return new ScriptedPlayer(name, index, color);
    }

    // Draws and then passes without playing the drawn card.
    public static ScriptedPlayer drawsAndPasses(String name) {
        return new ScriptedPlayer(name, -1, "R", false, true);
    }

    // Draws and then plays the drawn card if it is legal (calling the color).
    public static ScriptedPlayer drawsAndPlays(String name, String color) {
        return new ScriptedPlayer(name, -1, color, true, true);
    }

    // Plays the card at the index but deliberately forgets to call UNO.
    public static ScriptedPlayer playsButForgetsUno(String name, int index) {
        return new ScriptedPlayer(name, index, "R", false, false);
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
        return choice;
    }

    @Override
    public String callColor(List<String> hand) {
        return colorToCall;
    }

    @Override
    public boolean shouldPlayDrawnCard(String drawnCard, String upCard, String calledColor) {
        return playDrawn;
    }

    @Override
    public boolean callUno() {
        return callsUno;
    }
}
