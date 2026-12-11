package tictactoe;

/** A player who picks cells by clicking (or pressing 1-9). */
public class HumanPlayer extends GamePlayer {
    private int selectedMove = -1;

    public HumanPlayer(String name, char symbol) {
        super(name, symbol);
    }

    public void selectMove(int index) {
        if (index < 0 || index > 8) {
            throw new IllegalArgumentException("Please select a valid board cell.");
        }
        selectedMove = index;
    }

    @Override
    public int chooseMove(GameBoard board) {
        if (board == null) {
            throw new IllegalArgumentException("Game board cannot be null.");
        }

        int move = selectedMove;
        selectedMove = -1;

        if (move == -1 || !board.isCellEmpty(move)) {
            throw new IllegalArgumentException("Please select an empty cell.");
        }
        return move;
    }

    @Override
    public String getRoleLabel() {
        return "PLAYER";
    }
}
