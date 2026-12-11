package tictactoe;



import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Game rules and turn order. The window only asks this class what to show. */
public class GameController {
    private final GameBoard board;
    private final ScoreManager scoreManager;
    private final List<MoveRecord> history = new ArrayList<>();

    private GamePlayer playerOne;
    private GamePlayer playerTwo;

    private GamePlayer playerX;
    private GamePlayer playerO;
    private GamePlayer currentPlayer;

    private boolean vsComputer;
    private boolean gameOver;
    private char winner = ' ';

    public GameController() {
        board = new GameBoard();
        scoreManager = new ScoreManager();
    }

    /** Starts a game with default names and NORMAL difficulty (method overloading). */
    public void startNewGame(String mode, char playerMark) {
        startNewGame(mode, playerMark, "Player 1", "Player 2", Difficulty.NORMAL);
    }

    public void startNewGame(String mode, char playerMark, String playerOneName,
                             String playerTwoName, Difficulty difficulty) {
        if (!"CPU".equals(mode) && !"PLAYER".equals(mode)) {
            throw new IllegalArgumentException("Please choose a valid game mode.");
        }
        if (playerMark != 'X' && playerMark != 'O') {
            throw new IllegalArgumentException("Please choose X or O.");
        }

        boolean cpu = "CPU".equals(mode);
        char otherMark = playerMark == 'X' ? 'O' : 'X';

        // Build the players first. If a name is invalid this throws and the
        // game that is already running is left untouched.
        GamePlayer one = new HumanPlayer(playerOneName, playerMark);
        GamePlayer two;
        if (cpu) {
            two = new ComputerPlayer("Computer", otherMark,
                difficulty == null ? Difficulty.NORMAL : difficulty);
        } else {
            two = new HumanPlayer(playerTwoName, otherMark);
            if (one.getName().equalsIgnoreCase(two.getName())) {
                throw new IllegalArgumentException("Both players need different names.");
            }
        }

        playerOne = one;
        playerTwo = two;
        vsComputer = cpu;
        playerX = playerMark == 'X' ? playerOne : playerTwo;
        playerO = playerMark == 'O' ? playerOne : playerTwo;

        startRound();
    }

    private void startRound() {
        board.reset();
        history.clear();
        gameOver = false;
        winner = ' ';
        currentPlayer = playerX; // X always takes the first turn.
    }

    public void playHumanMove(int index) {
        if (gameOver || currentPlayer == null || currentPlayer.isComputer()) {
            return;
        }
        if (index < 0 || index > 8 || !board.isCellEmpty(index)) {
            throw new IllegalArgumentException("Please choose an empty cell.");
        }

        ((HumanPlayer) currentPlayer).selectMove(index);
        processCurrentMove();
    }

    /** The window calls this (after a short "thinking" delay) when it is the computer's turn. */
    public void playComputerMove() {
        if (gameOver || currentPlayer == null || !currentPlayer.isComputer()) {
            return;
        }
        processCurrentMove();
    }

    private void processCurrentMove() {
        // Polymorphism: the same call uses HumanPlayer or ComputerPlayer behavior.
        int move = currentPlayer.chooseMove(board);
        if (move < 0) {
            return;
        }

        board.makeMove(move, currentPlayer.getSymbol());
        history.add(new MoveRecord(history.size() + 1, currentPlayer.getName(),
            currentPlayer.getSymbol(), move));

        winner = board.getWinner();
        if (winner != ' ') {
            gameOver = true;
            if (winner == playerOne.getSymbol()) {
                scoreManager.recordPlayerOneWin();
            } else {
                scoreManager.recordPlayerTwoWin();
            }
            return;
        }

        if (board.isFull()) {
            gameOver = true;
            scoreManager.recordDraw();
            return;
        }

        currentPlayer = currentPlayer == playerX ? playerO : playerX;
    }

    /** Clears the board for another round. Scores are kept. */
    public void resetRound() {
        if (playerX == null || playerO == null) {
            return;
        }
        startRound();
    }

    public void resetScores() {
        scoreManager.reset();
    }

    // ---------- Read-only information for the window ----------

    public GameBoard getBoard() {
        return board;
    }

    public List<MoveRecord> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public int getLastMoveIndex() {
        return history.isEmpty() ? -1 : history.get(history.size() - 1).getCell();
    }

    public int[] getWinningLine() {
        return board.getWinningLine();
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isHumanTurn() {
        return currentPlayer != null && !currentPlayer.isComputer() && !gameOver;
    }

    public boolean isComputerTurn() {
        return currentPlayer != null && currentPlayer.isComputer() && !gameOver;
    }

    public boolean isVsComputer() {
        return vsComputer;
    }

    public char getCurrentSymbol() {
        return currentPlayer == null ? ' ' : currentPlayer.getSymbol();
    }

    public String getCurrentPlayerName() {
        return currentPlayer == null ? "" : currentPlayer.getName();
    }

    public char getWinner() {
        return winner;
    }

    public String getStatusText() {
        if (winner != ' ') {
            return getPlayerName(winner).toUpperCase() + " WINS!";
        }
        if (gameOver) {
            return "IT'S A DRAW!";
        }
        if (currentPlayer == null) {
            return "";
        }
        if (currentPlayer.isComputer()) {
            return currentPlayer.getName().toUpperCase() + " IS THINKING...";
        }
        return currentPlayer.getName().toUpperCase() + "'S TURN (" + currentPlayer.getSymbol() + ")";
    }

    public String getPlayerName(char symbol) {
        GamePlayer player = symbol == 'X' ? playerX : playerO;
        return player == null ? String.valueOf(symbol) : player.getName();
    }

    public String getPlayerOneName() {
        return playerOne == null ? "Player 1" : playerOne.getName();
    }

    public String getPlayerTwoName() {
        return playerTwo == null ? "Player 2" : playerTwo.getName();
    }

    public char getPlayerOneSymbol() {
        return playerOne == null ? 'X' : playerOne.getSymbol();
    }

    public char getPlayerTwoSymbol() {
        return playerTwo == null ? 'O' : playerTwo.getSymbol();
    }

    public int getPlayerOneWins() {
        return scoreManager.getPlayerOneWins();
    }

    public int getPlayerTwoWins() {
        return scoreManager.getPlayerTwoWins();
    }

    public int getDraws() {
        return scoreManager.getDraws();
    }
}
