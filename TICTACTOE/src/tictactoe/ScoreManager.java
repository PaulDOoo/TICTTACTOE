package tictactoe;



/**
 * Keeps the score per PLAYER (not per X/O), so the totals stay correct
 * even when Player 1 switches marks between games.
 */
public class ScoreManager implements Resettable {
    private int playerOneWins;
    private int playerTwoWins;
    private int draws;

    public void recordPlayerOneWin() {
        playerOneWins++;
    }

    public void recordPlayerTwoWin() {
        playerTwoWins++;
    }

    public void recordDraw() {
        draws++;
    }

    public int getPlayerOneWins() {
        return playerOneWins;
    }

    public int getPlayerTwoWins() {
        return playerTwoWins;
    }

    public int getDraws() {
        return draws;
    }

    @Override
    public void reset() {
        playerOneWins = 0;
        playerTwoWins = 0;
        draws = 0;
    }
}
