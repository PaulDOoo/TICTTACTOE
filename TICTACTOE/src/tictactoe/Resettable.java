package tictactoe;

/**
 * Abstraction: anything that can be put back to its starting state
 * (the board and the scores). Classes decide HOW they reset themselves.
 */
public interface Resettable {
    void reset();
}
