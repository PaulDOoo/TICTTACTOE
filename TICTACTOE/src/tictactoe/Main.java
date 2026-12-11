package tictactoe;



import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Smoother text rendering.
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            Theme.install();
            GameWindow window = new GameWindow();
            window.setVisible(true);
        });
    }
}
