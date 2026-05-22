import java.util.List;

public interface Player {
    String getName();
    boolean isHuman();
    int chooseCard(List<String> hand, String upCard, String calledColor);
    String callColor(List<String> hand);
    boolean shouldPlayDrawnCard(String drawnCard, String upCard, String calledColor);
}
