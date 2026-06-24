import java.util.List;

public interface Player {
    String getName();
    boolean isHuman();
    int chooseCard(List<String> hand, String upCard, String calledColor);
    String callColor(List<String> hand);
    boolean shouldPlayDrawnCard(String drawnCard, String upCard, String calledColor);

    // Called when a play leaves the player holding exactly one card. Returning
    // true declares "UNO"; returning false misses the call and is penalized.
    boolean callUno();
}
