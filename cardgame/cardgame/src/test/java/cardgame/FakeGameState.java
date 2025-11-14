package cardgame;

import java.util.ArrayList;

class FakeGameState extends GameState {
    private boolean gameOver = false;
    private int winner = -1;

    public FakeGameState() {
        super(new ArrayList<>());
    }

    @Override
    public synchronized boolean declareWinner(int id) {
        if (!gameOver) {
            gameOver = true;
            winner = id;
            return true;
        }
        return false;
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    @Override
    public int getWinnerId() {
        return winner;
    }
}
