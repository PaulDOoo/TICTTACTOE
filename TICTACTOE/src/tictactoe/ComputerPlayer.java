package tictactoe;



import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** A computer opponent with three difficulty levels. */
public class ComputerPlayer extends GamePlayer {
    private final Random random = new Random();
    private Difficulty difficulty;

    // Constructor overloading: default difficulty is NORMAL.
    public ComputerPlayer(String name, char symbol) {
        this(name, symbol, Difficulty.NORMAL);
    }

    public ComputerPlayer(String name, char symbol, Difficulty difficulty) {
        super(name, symbol);
        setDifficulty(difficulty);
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty cannot be null.");
        }
        this.difficulty = difficulty;
    }

    @Override
    public boolean isComputer() {
        return true;
    }

    @Override
    public String getRoleLabel() {
        return "CPU · " + difficulty.getLabel();
    }

    @Override
    public int chooseMove(GameBoard board) {
        if (board == null) {
            throw new IllegalArgumentException("Game board cannot be null.");
        }
        if (board.isFull()) {
            return -1;
        }

        switch (difficulty) {
            case EASY:
                return randomMove(board);
            case HARD:
                return bestMove(board);
            case NORMAL:
            default:
                return normalMove(board);
        }
    }

    /** EASY: any empty cell. */
    private int randomMove(GameBoard board) {
        List<Integer> available = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (board.isCellEmpty(i)) {
                available.add(i);
            }
        }
        return available.isEmpty() ? -1 : available.get(random.nextInt(available.size()));
    }

    /** NORMAL: win if possible, block the opponent, then center, corners, anything. */
    private int normalMove(GameBoard board) {
        int move = findWinningMove(board, getSymbol());
        if (move != -1) {
            return move;
        }

        move = findWinningMove(board, opponentSymbol());
        if (move != -1) {
            return move;
        }

        if (board.isCellEmpty(4)) {
            return 4;
        }

        int[] corners = {0, 2, 6, 8};
        List<Integer> availableCorners = new ArrayList<>();
        for (int corner : corners) {
            if (board.isCellEmpty(corner)) {
                availableCorners.add(corner);
            }
        }
        if (!availableCorners.isEmpty()) {
            return availableCorners.get(random.nextInt(availableCorners.size()));
        }

        return randomMove(board);
    }

    private int findWinningMove(GameBoard board, char symbol) {
        for (int[] line : GameBoard.getWinningCombinations()) {
            int count = 0;
            int empty = -1;

            for (int position : line) {
                if (board.getCell(position) == symbol) {
                    count++;
                } else if (board.isCellEmpty(position)) {
                    empty = position;
                }
            }

            if (count == 2 && empty != -1) {
                return empty;
            }
        }
        return -1;
    }

    /** HARD: minimax. It never loses; it picks randomly among equally good moves. */
    private int bestMove(GameBoard board) {
        char[] cells = board.snapshot();
        int bestScore = Integer.MIN_VALUE;
        List<Integer> bestMoves = new ArrayList<>();

        for (int i = 0; i < 9; i++) {
            if (cells[i] != ' ') {
                continue;
            }
            cells[i] = getSymbol();
            int score = minimax(cells, false, 1);
            cells[i] = ' ';

            if (score > bestScore) {
                bestScore = score;
                bestMoves.clear();
            }
            if (score == bestScore) {
                bestMoves.add(i);
            }
        }
        return bestMoves.get(random.nextInt(bestMoves.size()));
    }

    private int minimax(char[] cells, boolean computerTurn, int depth) {
        char winner = winnerOf(cells);
        if (winner == getSymbol()) {
            return 10 - depth;
        }
        if (winner == opponentSymbol()) {
            return depth - 10;
        }

        boolean full = true;
        int best = computerTurn ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (int i = 0; i < 9; i++) {
            if (cells[i] != ' ') {
                continue;
            }
            full = false;
            cells[i] = computerTurn ? getSymbol() : opponentSymbol();
            int score = minimax(cells, !computerTurn, depth + 1);
            cells[i] = ' ';
            best = computerTurn ? Math.max(best, score) : Math.min(best, score);
        }
        return full ? 0 : best;
    }

    private char winnerOf(char[] cells) {
        for (int[] line : GameBoard.getWinningCombinations()) {
            char first = cells[line[0]];
            if (first != ' ' && first == cells[line[1]] && first == cells[line[2]]) {
                return first;
            }
        }
        return ' ';
    }

    private char opponentSymbol() {
        return getSymbol() == 'X' ? 'O' : 'X';
    }
}
