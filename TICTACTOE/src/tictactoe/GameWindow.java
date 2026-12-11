package tictactoe;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * The main window. It has three screens (MENU, SETUP, GAME) shown with a CardLayout.
 * All game rules live in GameController; this class only displays and handles events.
 */
public class GameWindow extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final String MENU = "MENU";
    private static final String SETUP = "SETUP";
    private static final String GAME = "GAME";

    private static final int COMPUTER_DELAY_MS = 650;   // short "thinking" pause
    private static final int GAME_OVER_DELAY_MS = 800;  // lets the winning line show first

    private final GameController controller = new GameController();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    private String currentScreen = MENU;
    private char selectedMark = 'X';
    private String gameMode = "CPU";
    private Difficulty selectedDifficulty = Difficulty.NORMAL;

    private Timer computerTimer;
    private Timer gameOverTimer;

    // Menu screen
    private RoundedButton xButton;
    private RoundedButton oButton;

    // Setup screen
    private JLabel playerOneTag;
    private JLabel opponentTag;
    private JLabel computerTag;
    private JTextField playerOneField;
    private JTextField playerTwoField;
    private JLabel errorLabel;
    private JPanel opponentCards;
    private final RoundedButton[] difficultyButtons = new RoundedButton[Difficulty.values().length];

    // Game screen
    private RoundedPanel statusPill;
    private JLabel turnLabel;
    private RoundedPanel playerOneCard;
    private RoundedPanel playerTwoCard;
    private JLabel playerOneNameLabel;
    private JLabel playerTwoNameLabel;
    private JLabel playerOneScoreLabel;
    private JLabel playerTwoScoreLabel;
    private JLabel drawScoreLabel;
    private DefaultTableModel historyModel;
    private JTable historyTable;
    private final CellButton[] boardButtons = new CellButton[9];

    public GameWindow() {
        setTitle("Tic-Tac-Toe");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1000, 760);
        setMinimumSize(new Dimension(900, 700));
        setLocationRelativeTo(null);
        setResizable(true);

        // Event handling: ask before closing.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                exitGame();
            }
        });

        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.add(createMenuScreen(), MENU);
        mainPanel.add(createSetupScreen(), SETUP);
        mainPanel.add(createGameScreen(), GAME);

        setContentPane(mainPanel);
        setupKeyBindings();
        showScreen(MENU);
    }

    // ======================================================================
    //  Reusable builders
    // ======================================================================

    private JLabel makeLabel(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(Theme.font(style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JLabel makeLogo(int size) {
        String html = "<html><span style='color:" + Theme.hex(Theme.TURQUOISE) + "'>X</span>"
            + "&nbsp;<span style='color:" + Theme.hex(Theme.YELLOW) + "'>O</span></html>";
        JLabel logo = new JLabel(html, SwingConstants.CENTER);
        logo.setFont(Theme.font(Font.BOLD, size));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        return logo;
    }

    private RoundedPanel makeCard() {
        RoundedPanel card = new RoundedPanel(Theme.PANEL, 32);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(36, 48, 36, 48));
        return card;
    }

    private RoundedButton createMenuButton(String text, Color fill, Color textColor) {
        RoundedButton button = new RoundedButton(text, fill, textColor);
        button.setFont(Theme.font(Font.BOLD, 16));
        button.setPreferredSize(new Dimension(380, 54));
        button.setMaximumSize(new Dimension(380, 54));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }

    private RoundedButton createSmallButton(String text, Color fill, Color textColor) {
        RoundedButton button = new RoundedButton(text, fill, textColor);
        button.setFont(Theme.font(Font.BOLD, 12));
        button.setPreferredSize(new Dimension(112, 38));
        return button;
    }

    private JTextField createNameField(String defaultText) {
        JTextField field = new JTextField(defaultText);
        field.setFont(Theme.font(Font.BOLD, 20));
        field.setHorizontalAlignment(SwingConstants.CENTER);
        field.setBackground(Theme.BACKGROUND);
        field.setForeground(Theme.WHITE);
        field.setCaretColor(Theme.WHITE);
        field.setSelectionColor(Theme.PANEL_LIGHT);
        field.setSelectedTextColor(Theme.WHITE);
        field.setBorder(fieldBorder(Theme.PANEL_LIGHT));
        field.setPreferredSize(new Dimension(380, 50));
        field.setMaximumSize(new Dimension(380, 50));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        field.setToolTipText("Up to 12 characters");

        // Event handling: highlight the field while typing, Enter starts the game.
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                field.setBorder(fieldBorder(Theme.TURQUOISE));
                field.selectAll();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                field.setBorder(fieldBorder(Theme.PANEL_LIGHT));
            }
        });
        field.addActionListener(e -> startSelectedGame());
        return field;
    }

    private Border fieldBorder(Color line) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(line, 2, true),
            BorderFactory.createEmptyBorder(4, 12, 4, 12));
    }

    // ======================================================================
    //  Screen 1: Menu
    // ======================================================================

    private JPanel createMenuScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BACKGROUND);

        RoundedPanel card = makeCard();

        JLabel logo = makeLogo(88);
        JLabel tagline = makeLabel("CLASSIC TIC-TAC-TOE", Font.BOLD, 13, Theme.LIGHT);
        JLabel instruction = makeLabel("PICK PLAYER 1'S MARK", Font.BOLD, 15, Theme.WHITE);

        JPanel markPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        markPanel.setOpaque(false);
        markPanel.setPreferredSize(new Dimension(380, 84));
        markPanel.setMaximumSize(new Dimension(380, 84));
        markPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        xButton = new RoundedButton("X", Theme.TURQUOISE, Theme.BACKGROUND);
        oButton = new RoundedButton("O", Theme.YELLOW, Theme.BACKGROUND);
        xButton.setFont(Theme.font(Font.BOLD, 44));
        oButton.setFont(Theme.font(Font.BOLD, 44));
        xButton.addActionListener(e -> {
            selectedMark = 'X';
            updateMarkSelection();
        });
        oButton.addActionListener(e -> {
            selectedMark = 'O';
            updateMarkSelection();
        });
        markPanel.add(xButton);
        markPanel.add(oButton);
        updateMarkSelection();

        JLabel reminder = makeLabel("REMEMBER: X GOES FIRST", Font.PLAIN, 13, Theme.LIGHT);

        RoundedButton cpuButton = createMenuButton("NEW GAME (VS CPU)", Theme.YELLOW, Theme.BACKGROUND);
        RoundedButton playerButton = createMenuButton("NEW GAME (VS PLAYER)", Theme.TURQUOISE, Theme.BACKGROUND);
        RoundedButton resetScoresButton = createMenuButton("RESET ALL SCORES", Theme.PANEL_LIGHT, Theme.WHITE);

        cpuButton.addActionListener(e -> openSetup("CPU"));
        playerButton.addActionListener(e -> openSetup("PLAYER"));
        resetScoresButton.addActionListener(e -> resetAllScores());

        card.add(logo);
        card.add(tagline);
        card.add(Box.createVerticalStrut(28));
        card.add(instruction);
        card.add(Box.createVerticalStrut(14));
        card.add(markPanel);
        card.add(Box.createVerticalStrut(12));
        card.add(reminder);
        card.add(Box.createVerticalStrut(30));
        card.add(cpuButton);
        card.add(Box.createVerticalStrut(12));
        card.add(playerButton);
        card.add(Box.createVerticalStrut(12));
        card.add(resetScoresButton);

        panel.add(card);
        return panel;
    }

    private void updateMarkSelection() {
        styleMarkButton(xButton, selectedMark == 'X', Theme.TURQUOISE);
        styleMarkButton(oButton, selectedMark == 'O', Theme.YELLOW);
    }

    private void styleMarkButton(RoundedButton button, boolean selected, Color markColor) {
        button.setFillColor(selected ? markColor : Theme.PANEL_LIGHT);
        button.setForeground(selected ? Theme.BACKGROUND : markColor);
    }

    private void openSetup(String mode) {
        gameMode = mode;
        updateSetupScreen();
        showScreen(SETUP);
    }

    // ======================================================================
    //  Screen 2: Match setup (names + difficulty)
    // ======================================================================

    private JPanel createSetupScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BACKGROUND);

        RoundedPanel card = makeCard();

        JLabel title = makeLabel("MATCH SETUP", Font.BOLD, 13, Theme.LIGHT);

        // Player 1
        playerOneTag = makeLabel("PLAYER 1 (X)", Font.BOLD, 22, Theme.TURQUOISE);
        playerOneField = createNameField("Player 1");

        JLabel versus = makeLabel("VS", Font.BOLD, 40, Theme.WHITE);

        // Opponent: either a computer (with difficulty) or a second player (with a name)
        opponentCards = new JPanel(new CardLayout());
        opponentCards.setOpaque(false);
        opponentCards.add(createComputerPanel(), "CPU");
        opponentCards.add(createPlayerTwoPanel(), "PLAYER");

        errorLabel = makeLabel(" ", Font.BOLD, 13, Theme.DANGER);

        RoundedButton startButton = createMenuButton("START GAME", Theme.TURQUOISE, Theme.BACKGROUND);
        startButton.addActionListener(e -> startSelectedGame());

        RoundedButton backButton = createMenuButton("BACK TO MENU", Theme.PANEL_LIGHT, Theme.WHITE);
        backButton.addActionListener(e -> showScreen(MENU));

        card.add(title);
        card.add(Box.createVerticalStrut(22));
        card.add(playerOneTag);
        card.add(Box.createVerticalStrut(10));
        card.add(playerOneField);
        card.add(Box.createVerticalStrut(14));
        card.add(versus);
        card.add(Box.createVerticalStrut(14));
        card.add(opponentCards);
        card.add(Box.createVerticalStrut(10));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(startButton);
        card.add(Box.createVerticalStrut(12));
        card.add(backButton);

        panel.add(card);
        return panel;
    }

    private JPanel createComputerPanel() {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        computerTag = makeLabel("COMPUTER (O)", Font.BOLD, 22, Theme.YELLOW);

        JLabel caption = makeLabel("DIFFICULTY", Font.BOLD, 12, Theme.LIGHT);

        JPanel segments = new JPanel(new GridLayout(1, 3, 8, 0));
        segments.setOpaque(false);
        segments.setPreferredSize(new Dimension(380, 46));
        segments.setMaximumSize(new Dimension(380, 46));
        segments.setAlignmentX(Component.CENTER_ALIGNMENT);

        Difficulty[] levels = Difficulty.values();
        for (int i = 0; i < levels.length; i++) {
            final Difficulty level = levels[i];
            RoundedButton button = new RoundedButton(level.getLabel(), Theme.PANEL_LIGHT, Theme.WHITE);
            button.setFont(Theme.font(Font.BOLD, 13));
            button.addActionListener(e -> {
                selectedDifficulty = level;
                updateDifficultyButtons();
            });
            difficultyButtons[i] = button;
            segments.add(button);
        }
        updateDifficultyButtons();

        box.add(computerTag);
        box.add(Box.createVerticalStrut(12));
        box.add(caption);
        box.add(Box.createVerticalStrut(6));
        box.add(segments);
        return box;
    }

    private JPanel createPlayerTwoPanel() {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        opponentTag = makeLabel("PLAYER 2 (O)", Font.BOLD, 22, Theme.YELLOW);
        playerTwoField = createNameField("Player 2");

        box.add(opponentTag);
        box.add(Box.createVerticalStrut(10));
        box.add(playerTwoField);
        return box;
    }

    private void updateDifficultyButtons() {
        Difficulty[] levels = Difficulty.values();
        for (int i = 0; i < levels.length; i++) {
            boolean selected = levels[i] == selectedDifficulty;
            difficultyButtons[i].setFillColor(selected ? Theme.YELLOW : Theme.PANEL_LIGHT);
            difficultyButtons[i].setForeground(selected ? Theme.BACKGROUND : Theme.WHITE);
        }
    }

    private void updateSetupScreen() {
        char otherMark = selectedMark == 'X' ? 'O' : 'X';

        playerOneTag.setText("PLAYER 1 (" + selectedMark + ")");
        playerOneTag.setForeground(Theme.markColor(selectedMark));

        computerTag.setText("COMPUTER (" + otherMark + ")");
        computerTag.setForeground(Theme.markColor(otherMark));
        opponentTag.setText("PLAYER 2 (" + otherMark + ")");
        opponentTag.setForeground(Theme.markColor(otherMark));

        ((CardLayout) opponentCards.getLayout()).show(opponentCards, gameMode);
        errorLabel.setText(" ");
    }

    private void startSelectedGame() {
        if (!SETUP.equals(currentScreen)) {
            return;
        }
        try {
            stopTimers();
            controller.startNewGame(gameMode, selectedMark, playerOneField.getText(),
                playerTwoField.getText(), selectedDifficulty);
            errorLabel.setText(" ");
            refreshGameScreen();
            showScreen(GAME);
            scheduleComputerIfNeeded();
        } catch (IllegalArgumentException ex) {
            // Wrong input shows a message instead of crashing.
            errorLabel.setText(ex.getMessage());
        }
    }

    // ======================================================================
    //  Screen 3: Game
    // ======================================================================

    private JPanel createGameScreen() {
        JPanel panel = new JPanel(new BorderLayout(18, 16));
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 28, 18, 28));

        panel.add(createTopBar(), BorderLayout.NORTH);
        panel.add(createBoard(), BorderLayout.CENTER);
        panel.add(createSidePanel(), BorderLayout.EAST);

        JLabel tip = makeLabel("TIP: PRESS KEYS 1-9 TO PLACE YOUR MARK", Font.PLAIN, 12, Theme.LIGHT);
        panel.add(tip, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout(14, 0));
        top.setOpaque(false);

        JLabel logo = makeLogo(38);

        statusPill = new RoundedPanel(Theme.PANEL, 26);
        statusPill.setLayout(new GridBagLayout());
        statusPill.setPreferredSize(new Dimension(380, 48));
        turnLabel = makeLabel("", Font.BOLD, 18, Theme.WHITE);
        statusPill.add(turnLabel);

        JPanel pillHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pillHolder.setOpaque(false);
        pillHolder.add(statusPill);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        buttons.setOpaque(false);

        RoundedButton restartButton = createSmallButton("RESTART", Theme.PANEL_LIGHT, Theme.WHITE);
        restartButton.setToolTipText("Restart this round; keep the scores");
        restartButton.addActionListener(e -> restartRound());

        RoundedButton newGameButton = createSmallButton("NEW GAME", Theme.TURQUOISE, Theme.BACKGROUND);
        newGameButton.setToolTipText("Start a new game and choose the mode again");
        newGameButton.addActionListener(e -> startNewGameFlow());

        RoundedButton menuButton = createSmallButton("MENU", Theme.PANEL_LIGHT, Theme.WHITE);
        menuButton.setToolTipText("Go back to the main menu");
        menuButton.addActionListener(e -> goToMenu());

        buttons.add(restartButton);
        buttons.add(newGameButton);
        buttons.add(menuButton);

        top.add(logo, BorderLayout.WEST);
        top.add(pillHolder, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.EAST);
        return top;
    }

    private JPanel createBoard() {
        JPanel boardPanel = new JPanel(new GridLayout(3, 3, 14, 14));
        boardPanel.setOpaque(false);

        for (int i = 0; i < 9; i++) {
            final int cellIndex = i;
            CellButton cell = new CellButton(i + 1);
            cell.addActionListener(e -> handleMove(cellIndex));
            boardButtons[i] = cell;
            boardPanel.add(cell);
        }

        // Keeps the board a perfect square, centered, whatever the window size.
        JPanel holder = new JPanel(null) {
            private static final long serialVersionUID = 1L;

            @Override
            public void doLayout() {
                int side = Math.min(getWidth(), getHeight());
                boardPanel.setBounds((getWidth() - side) / 2, (getHeight() - side) / 2, side, side);
            }
        };
        holder.setOpaque(false);
        holder.setPreferredSize(new Dimension(520, 520));
        holder.add(boardPanel);
        return holder;
    }

    private JPanel createSidePanel() {
        JPanel side = new JPanel(new BorderLayout(0, 16));
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(290, 0));

        // Scores: Player 1 / Ties / Player 2
        JPanel scores = new JPanel(new GridLayout(3, 1, 0, 10));
        scores.setOpaque(false);

        playerOneNameLabel = new JLabel();
        playerOneScoreLabel = new JLabel("0");
        playerTwoNameLabel = new JLabel();
        playerTwoScoreLabel = new JLabel("0");
        JLabel tiesNameLabel = new JLabel("TIES");
        drawScoreLabel = new JLabel("0");

        playerOneCard = createScoreRow(playerOneNameLabel, playerOneScoreLabel, Theme.TURQUOISE);
        RoundedPanel tiesCard = createScoreRow(tiesNameLabel, drawScoreLabel, Theme.LIGHT);
        playerTwoCard = createScoreRow(playerTwoNameLabel, playerTwoScoreLabel, Theme.YELLOW);

        scores.add(playerOneCard);
        scores.add(tiesCard);
        scores.add(playerTwoCard);

        // Move history (JTable)
        RoundedPanel historyCard = new RoundedPanel(Theme.PANEL, 24);
        historyCard.setLayout(new BorderLayout(0, 10));
        historyCard.setBorder(BorderFactory.createEmptyBorder(16, 14, 14, 14));

        JLabel historyTitle = new JLabel("MOVE HISTORY");
        historyTitle.setFont(Theme.font(Font.BOLD, 12));
        historyTitle.setForeground(Theme.LIGHT);
        historyTitle.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));

        JScrollPane scroll = new JScrollPane(createHistoryTable());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setViewportBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(Theme.PANEL);

        historyCard.add(historyTitle, BorderLayout.NORTH);
        historyCard.add(scroll, BorderLayout.CENTER);

        side.add(scores, BorderLayout.NORTH);
        side.add(historyCard, BorderLayout.CENTER);
        return side;
    }

    private RoundedPanel createScoreRow(JLabel nameLabel, JLabel scoreLabel, Color accent) {
        RoundedPanel card = new RoundedPanel(accent, 22);
        card.setLayout(new BorderLayout(10, 0));
        card.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        nameLabel.setFont(Theme.font(Font.BOLD, 14));
        nameLabel.setForeground(Theme.BACKGROUND);
        scoreLabel.setFont(Theme.font(Font.BOLD, 30));
        scoreLabel.setForeground(Theme.BACKGROUND);

        card.add(nameLabel, BorderLayout.CENTER);
        card.add(scoreLabel, BorderLayout.EAST);
        return card;
    }

    private JTable createHistoryTable() {
        historyModel = new DefaultTableModel(new String[] {"#", "PLAYER", "MARK", "CELL"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(historyModel);
        historyTable.setRowHeight(30);
        historyTable.setBackground(Theme.PANEL);
        historyTable.setForeground(Theme.WHITE);
        historyTable.setFont(Theme.font(Font.PLAIN, 13));
        historyTable.setShowGrid(false);
        historyTable.setIntercellSpacing(new Dimension(0, 0));
        historyTable.setFillsViewportHeight(true);
        historyTable.setFocusable(false);
        historyTable.setRowSelectionAllowed(false);
        historyTable.setBorder(null);

        JTableHeader header = historyTable.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, false, false, row, column);
                label.setOpaque(true);
                label.setBackground(Theme.PANEL_LIGHT);
                label.setForeground(Theme.LIGHT);
                label.setFont(Theme.font(Font.BOLD, 11));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(7, 4, 7, 4));
                return label;
            }
        });

        historyTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, false, false, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                label.setBackground(row % 2 == 0 ? Theme.PANEL : Theme.blend(Theme.PANEL, Theme.WHITE, 0.04f));
                String mark = String.valueOf(table.getValueAt(row, 2));
                label.setForeground(column == 2 ? Theme.markColor(mark.charAt(0)) : Theme.WHITE);
                label.setFont(Theme.font(column == 2 ? Font.BOLD : Font.PLAIN, 13));
                return label;
            }
        });

        int[] widths = {32, 104, 48, 56};
        for (int i = 0; i < widths.length; i++) {
            historyTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        return historyTable;
    }

    // ======================================================================
    //  Game flow
    // ======================================================================

    private void handleMove(int index) {
        if (controller.isGameOver() || !controller.isHumanTurn()) {
            return;
        }

        try {
            controller.playHumanMove(index);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }
        afterMove();
    }

    /** Refreshes the screen, then either ends the game or lets the computer reply. */
    private void afterMove() {
        refreshGameScreen();

        if (controller.isGameOver()) {
            gameOverTimer = new Timer(GAME_OVER_DELAY_MS, e -> showGameOverDialog());
            gameOverTimer.setRepeats(false);
            gameOverTimer.start();
        } else {
            scheduleComputerIfNeeded();
        }
    }

    private void scheduleComputerIfNeeded() {
        if (!controller.isComputerTurn()) {
            return;
        }
        stopTimers();
        computerTimer = new Timer(COMPUTER_DELAY_MS, e -> {
            try {
                controller.playComputerMove();
            } catch (RuntimeException ex) {
                showError("The computer could not move: " + ex.getMessage());
                return;
            }
            afterMove();
        });
        computerTimer.setRepeats(false);
        computerTimer.start();
    }

    private void stopTimers() {
        if (computerTimer != null) {
            computerTimer.stop();
        }
        if (gameOverTimer != null) {
            gameOverTimer.stop();
        }
    }

    private void showGameOverDialog() {
        String message = controller.getWinner() == ' '
            ? "It's a draw!"
            : controller.getPlayerName(controller.getWinner()) + " wins!";

        Object[] choices = {"PLAY AGAIN", "NEW GAME", "CLOSE"};
        int choice = JOptionPane.showOptionDialog(
            this,
            message + "\nWhat would you like to do?",
            "GAME OVER",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            choices,
            choices[0]
        );

        if (choice == 0) {
            playAgain();
        } else if (choice == 1) {
            startNewGameFlow();
        }
    }

    /** Starts the next round immediately, no confirmation. Scores are kept. */
    private void playAgain() {
        stopTimers();
        controller.resetRound();
        refreshGameScreen();
        scheduleComputerIfNeeded();
    }

    // Restart current round only. Scores are preserved.
    private void restartRound() {
        // Nothing to lose when the round is already finished.
        if (!controller.isGameOver()) {
            int answer = JOptionPane.showConfirmDialog(
                this,
                "Restart this round? Current round progress will be lost.",
                "Confirm Restart",
                JOptionPane.YES_NO_OPTION
            );
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        playAgain();
    }

    // New Game clears scores and returns to mode/symbol selection.
    private void startNewGameFlow() {
        int answer = JOptionPane.showConfirmDialog(
            this,
            "Start a completely new game? All current scores will be reset.",
            "Confirm New Game",
            JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            stopTimers();
            controller.resetScores();
            showScreen(MENU);
        }
    }

    private void goToMenu() {
        int answer = JOptionPane.showConfirmDialog(
            this,
            "Return to the main menu? Your current scores will be kept.",
            "Main Menu",
            JOptionPane.YES_NO_OPTION
        );
        if (answer == JOptionPane.YES_OPTION) {
            stopTimers();
            showScreen(MENU);
        }
    }

    private void resetAllScores() {
        int answer = JOptionPane.showConfirmDialog(
            this,
            "Reset all scores to zero?",
            "Reset Scores",
            JOptionPane.YES_NO_OPTION
        );
        if (answer == JOptionPane.YES_OPTION) {
            controller.resetScores();
            JOptionPane.showMessageDialog(this, "All scores have been reset.");
        }
    }

    private void exitGame() {
        int answer = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to exit the game?",
            "Exit Game",
            JOptionPane.YES_NO_OPTION
        );
        if (answer == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    private void showScreen(String name) {
        currentScreen = name;
        cardLayout.show(mainPanel, name);
    }

    // ======================================================================
    //  Updating the game screen
    // ======================================================================

    private void refreshGameScreen() {
        GameBoard board = controller.getBoard();
        int[] winningCells = controller.getWinningLine();
        int lastMove = controller.getLastMoveIndex();
        boolean humanTurn = controller.isHumanTurn();

        for (int i = 0; i < 9; i++) {
            CellButton cell = boardButtons[i];
            boolean empty = board.isCellEmpty(i);
            boolean winning = contains(winningCells, i);

            cell.setMark(board.getCell(i));
            cell.setPreviewMark(controller.getCurrentSymbol());
            cell.setWinning(winning);
            cell.setLastMove(i == lastMove && !winning);
            cell.setEnabled(empty && humanTurn);
            cell.setCursor(Cursor.getPredefinedCursor(
                empty && humanTurn ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }

        // Status pill: green on a win, neutral on a draw, mark-colored during play.
        turnLabel.setText(controller.getStatusText());
        if (controller.getWinner() != ' ') {
            statusPill.setFillColor(Theme.WIN_COLOR);
            turnLabel.setForeground(Theme.WHITE);
        } else if (controller.isGameOver()) {
            statusPill.setFillColor(Theme.PANEL_LIGHT);
            turnLabel.setForeground(Theme.WHITE);
        } else {
            statusPill.setFillColor(Theme.PANEL);
            turnLabel.setForeground(Theme.markColor(controller.getCurrentSymbol()));
        }

        // Scores follow the players, not the marks.
        char markOne = controller.getPlayerOneSymbol();
        char markTwo = controller.getPlayerTwoSymbol();
        playerOneCard.setFillColor(Theme.markColor(markOne));
        playerTwoCard.setFillColor(Theme.markColor(markTwo));
        playerOneNameLabel.setText(controller.getPlayerOneName().toUpperCase() + " (" + markOne + ")");
        playerTwoNameLabel.setText(controller.getPlayerTwoName().toUpperCase() + " (" + markTwo + ")");
        playerOneScoreLabel.setText(String.valueOf(controller.getPlayerOneWins()));
        playerTwoScoreLabel.setText(String.valueOf(controller.getPlayerTwoWins()));
        drawScoreLabel.setText(String.valueOf(controller.getDraws()));

        refreshHistory();
    }

    private void refreshHistory() {
        historyModel.setRowCount(0);
        for (MoveRecord move : controller.getHistory()) {
            historyModel.addRow(new Object[] {
                move.getNumber(), move.getPlayerName(), move.getSymbol(), move.getPosition()
            });
        }
        int last = historyModel.getRowCount() - 1;
        if (last >= 0) {
            historyTable.scrollRectToVisible(historyTable.getCellRect(last, 0, true));
        }
    }

    private boolean contains(int[] values, int target) {
        for (int value : values) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this, message, "Game Error", JOptionPane.WARNING_MESSAGE
        );
    }

    // ======================================================================
    //  Keyboard: keys 1-9 (and the number pad) play the matching cell
    // ======================================================================

    private void setupKeyBindings() {
        JRootPane root = getRootPane();
        InputMap inputMap = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = root.getActionMap();

        for (int i = 0; i < 9; i++) {
            final int cellIndex = i;
            String actionName = "playCell" + i;

            inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), actionName);
            inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD1 + i, 0), actionName);
            actionMap.put(actionName, new AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(ActionEvent e) {
                    if (GAME.equals(currentScreen)) {
                        handleMove(cellIndex);
                    }
                }
            });
        }
    }
}
