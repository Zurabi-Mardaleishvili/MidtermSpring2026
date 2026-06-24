import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final boolean quiet;
    private final Scanner scanner;

    public ConsoleUI(boolean quiet, Scanner scanner) {
        this.quiet = quiet;
        this.scanner = scanner;
    }

    public void printUpCard(String upCard, String calledColor) {
        if (!quiet) {
            System.out.println("\nUp card: " + upCard + (calledColor.equals("") ? "" : " called " + calledColor));
        }
    }

    public void printHand(String name, List<String> hand) {
        if (!quiet) {
            System.out.println(name + " hand: " + join(hand));
        }
    }

    public void printDraw(String name, String drawn) {
        if (!quiet) {
            System.out.println(name + " draws " + drawn);
        }
    }

    public void printPlay(String name, String cardRep) {
        if (!quiet) {
            System.out.println(name + " plays " + cardRep);
        }
    }

    public void printCall(String name, String calledColor) {
        if (!quiet) {
            System.out.println(name + " calls " + calledColor);
        }
    }

    public void printUno(String name) {
        if (!quiet) {
            System.out.println(name + " says UNO!");
        }
    }

    public void printUnoPenalty(String name) {
        if (!quiet) {
            System.out.println(name + " forgot to call UNO and draws 2 penalty cards.");
        }
    }

    public void printWin(String name, int points) {
        if (!quiet) {
            System.out.println(name + " wins and scores " + points);
        }
    }

    public void printPenalty(String name, String reason) {
        if (!quiet) {
            System.out.println(name + " " + reason + " and draws a penalty card.");
        }
    }

    public void printAction(String name, String action) {
        if (!quiet) {
            System.out.println(name + " " + action + ".");
        }
    }

    public void printMessage(String message) {
        if (!quiet) {
            System.out.println(message);
        }
    }

    public int askCard(List<String> hand, String upCard, String calledColor) {
        while (true) {
            System.out.print("Choose card index/code or draw: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("DRAW")) {
                return -1;
            }
            try {
                int index = Integer.parseInt(input);
                if (index >= 0 && index < hand.size()) {
                    if (GameRules.isLegal(hand.get(index), upCard, calledColor)) {
                        return index;
                    }
                    System.out.println("That card is not legal.");
                }
            } catch (Exception ignored) {
            }
            for (int i = 0; i < hand.size(); i++) {
                if (hand.get(i).equals(input)) {
                    if (GameRules.isLegal(hand.get(i), upCard, calledColor)) {
                        return i;
                    }
                    System.out.println("That card is not legal.");
                }
            }
            System.out.println("Card not found.");
        }
    }

    public String askColor() {
        while (true) {
            System.out.print("Call color R/Y/G/B: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("R")) return "R";
            if (input.equals("Y")) return "Y";
            if (input.equals("G")) return "G";
            if (input.equals("B")) return "B";
            System.out.println("Bad color.");
        }
    }

    public boolean askPlayDrawn(String drawn) {
        System.out.print("Play drawn card " + drawn + "? y/n: ");
        String answer = scanner.nextLine();
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }

    // Asks the human whether they want to call UNO now that they are down to one
    // card. Anything other than an explicit "yes" misses the call (and is
    // penalized), which mirrors the real-game pressure of remembering to shout.
    public boolean askUno() {
        System.out.print("You have one card left. Call UNO? y/n: ");
        String answer = scanner.nextLine();
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }

    // Running standings printed after each round so players can follow the race
    // to the target score.
    public void printRoundScores(List<String> names, int[] scores) {
        if (!quiet) {
            System.out.println("Scores so far:");
            for (int i = 0; i < names.size(); i++) {
                System.out.println("  " + names.get(i) + ": " + scores[i]);
            }
        }
    }

    public void printChampion(String name, int score, int target) {
        System.out.println("\n*** " + name + " reaches " + score
                + " points and wins the match! (target " + target + ") ***");
    }

    public void printFinalScores(List<String> names, int[] scores) {
        System.out.println("\nFinal scores:");
        for (int i = 0; i < names.size(); i++) {
            System.out.println(names.get(i) + ": " + scores[i]);
        }
    }

    private String join(List<String> cards) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            sb.append(i).append(":").append(cards.get(i));
            if (i < cards.size() - 1) {
                sb.append(" ");
            }
        }
        return sb.toString();
    }
}
