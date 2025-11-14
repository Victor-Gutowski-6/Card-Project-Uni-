package cardgame;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/*
 * The player class includes logging methods that simply help with logging to the files.
 * These methods are very simple and dont need testing as all they do is generate strings
 * Also, they are indirectly tested through just looking at the generated text in the log files,
 * if the format looks correct, the methods work as intended.
 */


 /*
  * As java doesn't let you test private methods directly, these methods will need to be tested through other public methods.
  * 
  * The handToString method is not used in any public methods, its tested through the logging methods,
  * therefore, using the same reasoning as above, we will know if the method doesnt work as inteded.
  * 
  * The hasWinningHand method doesn't have this issue, we can test it through the run method,
  * as the run method will end the game if a player has a winning hand.
  *
  * The same goes for chooseDiscard, it is used in the run method to choose which card to discard.
  *
  * UPDATE:
  * hasWinningHand and chooseDiscard were not very easily testable through the public run method,
  * so we did some research and it was decided to use reflection to test these methods directly.
  * This is not ideal, but it is better than not testing them at all.
  */

public class PlayerTest {
    
  /* === hasWinningHand Tests === */
  @Test
  public void testHasWinningHandTrue() throws Exception {
      // Create fake decks and gameState
      Deck drawDeck = null;
      Deck discardDeck = null;
      GameState State = null;

      // Create a winning hand
      List<Card> hand = Arrays.asList(new Card(3), new Card(3), new Card(3), new Card(3));
      Player player = new Player(1, drawDeck, discardDeck, State, hand);
      Method method = Player.class.getDeclaredMethod("hasWinningHand");
      method.setAccessible(true);

      boolean result = (boolean) method.invoke(player);
      assertTrue(result);
  }

  @Test
  public void testHasWinningHandFalse() throws Exception {
      Deck drawDeck = null;
      Deck discardDeck = null;
      GameState State = null;

      // Creates losing hand
      List<Card> hand = Arrays.asList(new Card(3), new Card(5), new Card(3), new Card(3));
      Player player = new Player(1, drawDeck, discardDeck, State, hand);
      Method method = Player.class.getDeclaredMethod("hasWinningHand");
      method.setAccessible(true);

      boolean result = (boolean) method.invoke(player);
      assertFalse(result);
  }

  /* === chooseDiscard Tests === */
  // Tests what happens if all cards are preffered but one
  @Test
  public void testChooseDiscardPreferred() throws Exception {
      Deck drawDeck = null;
      Deck discardDeck = null;
      GameState State = null;

      List<Card> hand = Arrays.asList(new Card(2), new Card(2), new Card(1), new Card(2));
      Player player = new Player(1, drawDeck, discardDeck, State, hand);
      Method method = Player.class.getDeclaredMethod("chooseDiscard");
      method.setAccessible(true);

      Card discarded = (Card) method.invoke(player);
      assertEquals(2, discarded.getValue());
  }
  
  
  @Test
  public void testChooseDiscardNotPreferred() throws Exception {
      Deck drawDeck = null;
      Deck discardDeck = null;
      GameState State = null;
      
      List<Card> hand = Arrays.asList(new Card(2), new Card(3), new Card(4), new Card(1));
      Player player = new Player(1, drawDeck, discardDeck, State, hand);
      Method method = Player.class.getDeclaredMethod("chooseDiscard");
      method.setAccessible(true);

      Card discarded = (Card) method.invoke(player);
      assertTrue(discarded.getValue() != 1);
  }

  @Test
  public void testChooseDiscardAllPreferred() throws Exception {
      Deck drawDeck = null;
      Deck discardDeck = null;
      GameState State = null;
      
      List<Card> hand = Arrays.asList(new Card(1), new Card(1), new Card(1), new Card(1));
      Player player = new Player(1, drawDeck, discardDeck, State, hand);
      Method method = Player.class.getDeclaredMethod("chooseDiscard");
      method.setAccessible(true);

      Card discarded = (Card) method.invoke(player);
      assertEquals(1, discarded.getValue());
  }
  
  /* === run Tests === */
  @Test
  public void testRunPlayerStartsWinning() throws Exception {
      FakeGameState state = new FakeGameState();
      FakeDeck drawDeck = new FakeDeck(1);
      FakeDeck discardDeck = new FakeDeck(2);

      List<Card> winningHand = Arrays.asList(
          new Card(1), new Card(1), new Card(1), new Card(1)
      );

      Player player = new Player(1, drawDeck, discardDeck, state, winningHand);

      Thread t = new Thread(player);
      t.start();
      t.join(2000); // 2s safety timeout

      assertTrue(state.isGameOver());
      assertEquals(1, state.getWinnerId());
  }

  @Test
  public void testPlayerWillNeverWin() throws Exception {
      FakeGameState state = new FakeGameState();
      // This player will never be able to get a winning hand
      FakeDeck drawDeck = new FakeDeck(1, new Card(2), new Card(3), new Card(4), new Card(5));
      FakeDeck discardDeck = new FakeDeck(2);

      List<Card> losingHand = Arrays.asList(new Card(1), new Card(2), new Card(3), new Card(4));

      Player player = new Player(1, drawDeck, discardDeck, state, losingHand);

      Thread t = new Thread(player);
      t.start();
      t.join(2000); 

      assertFalse(state.isGameOver());
  }
}
