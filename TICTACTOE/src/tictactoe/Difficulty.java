package tictactoe;



/** How smart the computer opponent plays. */
public enum Difficulty {
    EASY("EASY"),
    NORMAL("NORMAL"),
    HARD("HARD");

    private final String label;

    Difficulty(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
