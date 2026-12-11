package tictactoe;

/** One entry in the move history table. Immutable, so it is safe to share. */
public class MoveRecord {
    private final int number;
    private final String playerName;
    private final char symbol;
    private final int cell;

    public MoveRecord(int number, String playerName, char symbol, int cell) {
        if (cell < 0 || cell > 8) {
            throw new IllegalArgumentException("Invalid board position.");
        }
        this.number = number;
        this.playerName = playerName;
        this.symbol = symbol;
        this.cell = cell;
    }

    public int getNumber() {
        return number;
    }

    public String getPlayerName() {
        return playerName;
    }

    public char getSymbol() {
        return symbol;
    }

    public int getCell() {
        return cell;
    }

    /** Human readable position, e.g. "R1 C3" for the top-right cell. */
    public String getPosition() {
        return "R" + (cell / 3 + 1) + " C" + (cell % 3 + 1);
    }
}
