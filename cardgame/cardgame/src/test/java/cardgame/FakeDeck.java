package cardgame;

import java.util.Collections;
import java.util.LinkedList;
import java.util.Queue;

class FakeDeck extends Deck {
    private Queue<Card> queue = new LinkedList<>();

    public FakeDeck(int id, Card... cards) {
        super(id);
        Collections.addAll(queue, cards);
    }

    @Override
    public Card drawCardFromTop(boolean gameOver) {
        return queue.poll();
    }

    @Override
    public void addCardTOBottom(Card card) {
        queue.add(card);
    }
}