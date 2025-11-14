package cardgame;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Player extends Thread {
    private final int playerId;
    private final Deck leftDeck, rightDeck; // We draw from left and discard to right
    private final GameState gameState;
    private final List<Card> hand;
    private final PrintWriter log;
    private final Random random;

    // Constructor
    public Player(int playerId, Deck leftDeck, Deck rightDeck, GameState gameState, List<Card> firstHand) throws IOException {
        this.playerId = playerId;
        this.leftDeck = leftDeck;
        this.rightDeck = rightDeck;
        this.gameState = gameState;
        this.hand = new ArrayList<>(firstHand);
        this.log = new PrintWriter(new FileWriter("Player"+playerId+"_output.txt"));
        this.random = new Random();
    
        logInitialHand(); // Make sure to log the initial hand before game starts
    }

    //  Methods
    
    /*
     * Helper method for printing hand in the correct format.
     */
    private String handToString() {
        StringBuilder s = new StringBuilder();
        for (Card c : hand) {
            s.append(c.getValue()).append(" ");
        }
        return s.toString().trim();
    }
    
    private boolean hasWinningHand() {
        int firstCard = hand.get(0).getValue();
        
        if (hand.isEmpty()) return false;
        for (Card c : hand) {
            if (c.getValue() != firstCard) return false;
        }
        return true;
    }

    /*
     * Chooses which card to discard.
     * Wants to keep cards equal to playerId
     * This will create a list of all cards that can be discarded.
     */
    private Card chooseDiscard() {
        List<Card> notWant = new ArrayList<>();
        for (Card c : hand) {
            if (c.getValue() != playerId) {
                notWant.add(c);
            }
        }

        /*
         * If all cards are preffered discard a random one
         * This is here to prevent not being able to discard a card and keeping 5 cards if its preffered.
         */
        if (notWant.isEmpty()) {
            return hand.get(random.nextInt(hand.size()));
        } else {
            return notWant.get(random.nextInt(notWant.size()));
        }
    }

    /*
     * These methods are used to simplify the logging process.
     * We log the,
     * Initial hand
     * The moves each player makes
     * If a player has won and if a player exits.
     * A player informing another player of ended game.
     */
    
    private void logInitialHand() {
        log.println("Player " + playerId + " initial hand " + handToString());
    }

    private void logMove(int drawn, int discarded) {
        log.println("Player " + playerId + " draws a " + drawn + " from deck " + leftDeck.getId());
        log.println("Player " + playerId + " discards a " + discarded + " to deck " + rightDeck.getId());
        log.println("Player " + playerId + " current hand is " + handToString());
    }
    
    private void logWinnerExit() {
        log.println("player " + playerId + " wins");
        log.println("player " + playerId + " exits");
        log.println("player " + playerId + " final hand: " + handToString());
    }

    private void logInformedExit() {
        int winner = gameState.getWinnerId();
        log.println("player " + winner + " has informed player " + playerId + " that player " + winner + " has won");
        log.println("player " + playerId + " exits");
        log.println("player " + playerId + " hand: " + handToString());
    }
    
    @Override
    public void run() {
        try {
            // Check if player started with winning hand
            if (hasWinningHand()) {
                if (gameState.declareWinner(playerId)) {
                    logWinnerExit();
                }
                return;
            }

            // Main loop
            while (!gameState.isGameOver()) {
                // Draw
                Card drawn = leftDeck.drawCardFromTop(gameState.isGameOver());
                if (drawn == null) break;
                hand.add(drawn);

                // Discard
                Card discarded = chooseDiscard();
                hand.remove(discarded);
                rightDeck.addCardTOBottom(discarded);

                logMove(drawn.getValue(), discarded.getValue());

                // Check if this specific player won
                if (hasWinningHand()) {
                    if (gameState.declareWinner(playerId)) {
                        logWinnerExit();
                    }
                    break;
                }
            }

            // If the game ended but this specific player didn't win
            if (!hasWinningHand()) {
                logInformedExit();
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}