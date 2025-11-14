package cardgame;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class GameState {
    private final AtomicBoolean gameOver = new AtomicBoolean(false); // This is atomic to prevent 2 players winning at the same time.
    private final AtomicInteger winnerId = new AtomicInteger(0); // same logic as above ^.
    private final List<Deck> allDecks;

    // Constructor
    public GameState(List<Deck> allDecks) {
        this.allDecks = allDecks;
    }

    // Getters
    public int getWinnerId() {return winnerId.get();}
    public boolean isGameOver() {return gameOver.get();}
    public List<Deck> getDecks() {return allDecks;}

    // Methods

    /* This method checks if the game has been won,
     * if yes: it uses that players id as the winners id and then sets the game to be over
     * it then prints a short message and lets all other threads know that the game is over.
     * it returns whether the game is won, regardless of the outcome.  
     */ 
    public boolean declareWinner(int playerId) {
        boolean win = false;
        
        // This will also prevent race conditions.
        synchronized (this) {
            if(!gameOver.get()) {
                gameOver.set(true);
                winnerId.set(playerId);
                win = true;
            }
        }

        if(win) {
            System.out.println("Player " + playerId + " wins.");

            // We need to wake up all players waiting on empty decks
            for (Deck d: allDecks) {
                d.getLock().lock();
                try {
                    d.getNotEmpty().signalAll();
                } finally {
                    d.getLock().unlock();
                }
            }
        }
    
        return win;
    }
}