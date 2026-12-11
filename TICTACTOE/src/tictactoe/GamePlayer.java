package tictactoe;

/**
 * Abstraction + Inheritance: the superclass of every kind of player.
 * It defines WHAT a player must do (choose a move) but not HOW.
 */
public abstract class GamePlayer {
    private static final int MAX_NAME_LENGTH = 12;

    private String name;
    private char symbol;

    public GamePlayer(String name, char symbol) {
        setName(name);
        setSymbol(symbol);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be empty.");
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                "Player name must be " + MAX_NAME_LENGTH + " characters or fewer.");
        }
        this.name = name.trim();
    }

    public char getSymbol() {
        return symbol;
    }

    public void setSymbol(char symbol) {
        if (symbol != 'X' && symbol != 'O') {
            throw new IllegalArgumentException("Player symbol must be X or O.");
        }
        this.symbol = symbol;
    }

    /** Subclasses override this when they are controlled by the program. */
    public boolean isComputer() {
        return false;
    }

    // Each player type decides how it chooses a move.
    public abstract int chooseMove(GameBoard board);

    // Each player type describes itself differently (shown in the UI).
    public abstract String getRoleLabel();
}
