package cardgame;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class GameStateTest {

    // This method tests if declareWinner works if only one thread won
    @Test
    public void testDeclareWinnerSingleThread() {
        GameState gameState = new GameState(new java.util.ArrayList<>());

        boolean result = gameState.declareWinner(1);

        assertEquals(true, result);
        assertEquals(1, gameState.getWinnerId());
        assertEquals(true, gameState.isGameOver());
    }

    // This method tests if declareWinner works correctly with more than one thread trying to declare that they have won
    @Test
    public void testDeclareWinnerMultipleThreads() throws InterruptedException {
        GameState gameState = new GameState(new java.util.ArrayList<>());

        Thread t1 = new Thread(() -> {
            boolean result = gameState.declareWinner(1);
            assertEquals(true, result || gameState.getWinnerId() != 1); // t1 is the winner or t2 has won
        });

        Thread t2 = new Thread(() -> {
            boolean result = gameState.declareWinner(2);
            assertEquals(true, result || gameState.getWinnerId() != 2); // t2 is the winner or t1 has won
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        assertEquals(true, gameState.isGameOver());
        int winnerId = gameState.getWinnerId();
        assertEquals(true, winnerId == 1 || winnerId == 2);
    }

    // This method makes sure that once a winner is decided, it cannot change
    @Test
    public void testDeclareWinnerWinnerCantChange() {
        GameState gameState = new GameState(new java.util.ArrayList<>());

        boolean Winner1 = gameState.declareWinner(1);
        boolean Winner2 = gameState.declareWinner(2);

        assertEquals(true, Winner1);
        assertEquals(false, Winner2);
        assertEquals(1, gameState.getWinnerId());
        assertEquals(true, gameState.isGameOver());
    }    
}
