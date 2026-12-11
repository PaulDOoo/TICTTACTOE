package tictactoe;



/** The 3x3 board. Cells are numbered 0-8 from top-left to bottom-right. */
public class GameBoard implements Resettable {
    private final char[] cells = new char[9];

    private static final int[][] WINNING_COMBINATIONS = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
        {0, 4, 8}, {2, 4, 6}
    };

    public GameBoard() {
        reset();
    }

    /** Returns a copy of the winning lines so other classes cannot change them. */
    public static int[][] getWinningCombinations() {
        int[][] copy = new int[WINNING_COMBINATIONS.length][];
        for (int i = 0; i < copy.length; i++) {
            copy[i] = WINNING_COMBINATIONS[i].clone();
        }
        return copy;
    }

    public char getCell(int index) {
        validateIndex(index);
        return cells[index];
    }

    public boolean isCellEmpty(int index) {
        return getCell(index) == ' ';
    }

    public void makeMove(int index, char symbol) {
        validateIndex(index);

        if (symbol != 'X' && symbol != 'O') {
            throw new IllegalArgumentException("Symbol must be X or O.");
        }
        if (!isCellEmpty(index)) {
            throw new IllegalArgumentException("That cell is already occupied.");
        }

        cells[index] = symbol;
    }

    /** The three cells of the winning line, or an empty array if nobody has won. */
    public int[] getWinningLine() {
        for (int[] line : WINNING_COMBINATIONS) {
            char first = cells[line[0]];
            if (first != ' ' &&
                first == cells[line[1]] &&
                first == cells[line[2]]) {
                return line.clone();
            }
        }
        return new int[0];
    }

    public char getWinner() {
        int[] line = getWinningLine();
        return line.length == 0 ? ' ' : cells[line[0]];
    }

    public boolean isFull() {
        for (char cell : cells) {
            if (cell == ' ') {
                return false;
            }
        }
        return true;
    }

    /** A copy of the cells, used by the computer to try moves without touching the real board. */
    public char[] snapshot() {
        return cells.clone();
    }

    @Override
    public void reset() {
        for (int i = 0; i < cells.length; i++) {
            cells[i] = ' ';
        }
    }

    private void validateIndex(int index) {
        if (index < 0 || index >= cells.length) {
            throw new IllegalArgumentException("Invalid board position.");
        }
    }
}
