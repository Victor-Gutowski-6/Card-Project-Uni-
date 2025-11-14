package cardgame;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Deck {
    private final int id; // Decks id used for logging
    private final Deque<Card> cards;// Double ended queue is used here instead of a list, to make FIFO and FILO.
    private final ReentrantLock lock; // The lock
    private final Condition notEmpty;

    // Constructor
    public Deck(int id) {
        this.id = id;
        this.cards = new ArrayDeque<>();
        this.lock = new ReentrantLock();
        this.notEmpty = lock.newCondition();
    }

    // Getters
    public int getId() {return id;}
    public Deque getDeck() {return cards;}
    public ReentrantLock getLock() {return lock;}
    public Condition getNotEmpty() {return notEmpty;}

    // Methods
    public void addCardTOBottom(Card card) {
        lock.lock();
        try {
            cards.addLast(card);
            notEmpty.signalAll(); // Wake up any waiting threads, deck is no longer empty   
        } finally {
            lock.unlock();
        }
    }

    /*
     * Explanation of the gameOver parameter:
     * If we didn't have this, we could risk a deadlock at the end when a thread is waiting on a forever empty deck.
     */
    public Card drawCardFromTop(boolean gameOver) throws InterruptedException {
        lock.lock();
        try {
            while (cards.isEmpty() && !gameOver) {
                notEmpty.await(); // Releases the lock and waits since it has nothing to draw from
            }

            // If deck is empty dont return a card
            if (cards.isEmpty()) {
                return null;
            }
            
            return cards.pollFirst();
            
        } finally {
            lock.unlock();
        }
    }

    /*
     * This method take a copy of what is currently inside the deck, then returns it as a list.
     * It does this from the top card to the bottom card.
     * Used for logging purposes at the end of the game.
     */
    public List<Integer> returnDeckContent() {
        lock.lock();
        try {
            List<Integer> copy = new ArrayList<>(cards.size());
            for (Card c : cards) {
                copy.add(c.getValue());
            }
            return copy;

        } finally {
            lock.unlock();
        }
    }
}
