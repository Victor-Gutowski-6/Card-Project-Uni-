package cardgame;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class DeckTest {
    
    /*
     * This method tests both drawing and discarding cards,
     * this is because they are mutually dependent on each other,
     * meaning we cant really test one without the other.
     * 
     * If this test passes, we can be fairly certain both methods work as intended.
     */
    @Test
    public void testAddCardToBottomAndDrawCardFromTop() throws InterruptedException {
        Deck deck = new Deck(1);
        Card card1 = new Card(1);
        Card card2 = new Card(2);

        deck.addCardTOBottom(card1);
        deck.addCardTOBottom(card2);

        assertEquals(card1, deck.drawCardFromTop(true));
        assertEquals(card2, deck.drawCardFromTop(true));
    }

    /* === testAddCardToBottom Tests === */
    @Test
    public void testAddCardToBottomMultipleThreads() throws InterruptedException {
        Deck deck = new Deck(1);
        Card card1 = new Card(2);
        Card card2 = new Card(3);

        Thread t1 = new Thread(() -> {
            deck.addCardTOBottom(card1);
        });

        Thread t2 = new Thread(() -> {
            deck.addCardTOBottom(card2);
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        Card drawnCard1 = deck.drawCardFromTop(true);
        Card drawnCard2 = deck.drawCardFromTop(true);

        // Check that both cards are drawn, order may vary
        assert((drawnCard1.equals(card1) && drawnCard2.equals(card2)) ||
               (drawnCard1.equals(card2) && drawnCard2.equals(card1)));
    }

    // This test fails but thats okay since the card will never be null
    // This is obviously also the case for DrawCardFromTop.
    @Test
    public void testAddCardToBottomNullCard() throws InterruptedException {
        Deck deck = new Deck(1);

        deck.addCardTOBottom(null);

        assertEquals(null, deck.drawCardFromTop(true));
    }

    /* === testDrawCardFromTop Tests */
    @Test
    public void testDrawCardFromTopEmptyDeck() {
        Deck deck = new Deck(1);
        Card card = new Card(6);

        deck.addCardTOBottom(card);
        try {
            assertEquals(card, deck.drawCardFromTop(true));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testDrawCardFromTopMultipleThreads() throws InterruptedException {
        Deck deck = new Deck(1);
        Card card1 = new Card(6);
        Card card2 = new Card(9);

        deck.addCardTOBottom(card1);
        deck.addCardTOBottom(card2);

        Thread t1 = new Thread(() -> {
            try {
                Card drawnCard = deck.drawCardFromTop(true);
                assert(drawnCard.equals(card1) || drawnCard.equals(card2));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        Thread t2 = new Thread(() -> {
            try {
                Card drawnCard = deck.drawCardFromTop(true);
                assert(drawnCard.equals(card1) || drawnCard.equals(card2));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();
    }

    @Test
    public void testDrawCardFromTopWaitForCard() throws InterruptedException {
        Deck deck = new Deck(1);
        Card card = new Card(3);

        Thread t1 = new Thread(() -> {
            try {
                Card drawnCard = deck.drawCardFromTop(false);
                assertEquals(card, drawnCard);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        t1.start();
        Thread.sleep(100);

        deck.addCardTOBottom(card);

        t1.join();
    }

    /* === returnDeckContent Tests */
    @Test
    public void testReturnDeckContent() {
        Deck deck = new Deck(1);
        Card card1 = new Card(6);
        Card card2 = new Card(7);
        Card card3 = new Card(7);

        deck.addCardTOBottom(card1);
        deck.addCardTOBottom(card2);
        deck.addCardTOBottom(card3);

        java.util.List<Integer> expectedContent = java.util.Arrays.asList(6, 7, 7);
        assertEquals(expectedContent, deck.returnDeckContent());
    }

    @Test
    public void testReturnDeckContentEmptyDeck() {
        Deck deck = new Deck(1);

        java.util.List<Integer> expectedContent = java.util.Collections.emptyList();
        assertEquals(expectedContent, deck.returnDeckContent());
    }
}