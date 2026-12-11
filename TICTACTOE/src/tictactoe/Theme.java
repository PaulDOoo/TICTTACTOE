package tictactoe;



import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

/** Shared colors and fonts so every screen looks the same. */
public final class Theme {
    public static final Color BACKGROUND = new Color(20, 37, 45);
    public static final Color PANEL = new Color(32, 57, 68);
    public static final Color PANEL_LIGHT = new Color(46, 78, 91);
    public static final Color TURQUOISE = new Color(48, 190, 185);
    public static final Color YELLOW = new Color(245, 181, 54);
    public static final Color LIGHT = new Color(190, 210, 215);
    public static final Color WHITE = Color.WHITE;
    public static final Color WIN_COLOR = new Color(74, 145, 105);
    public static final Color DANGER = new Color(255, 128, 128);

    private static final String FAMILY = pickFamily();

    private Theme() {
    }

    private static String pickFamily() {
        String[] preferred = {"Segoe UI", "Helvetica Neue", "SF Pro Display", "Roboto", "Arial"};
        String[] available =
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String wanted : preferred) {
            for (String name : available) {
                if (name.equalsIgnoreCase(wanted)) {
                    return name;
                }
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int style, int size) {
        return new Font(FAMILY, style, size);
    }

    /** Turquoise for X, yellow for O. */
    public static Color markColor(char mark) {
        return mark == 'O' ? YELLOW : TURQUOISE;
    }

    public static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    /** Mixes two colors; t = 0 gives a, t = 1 gives b. */
    public static Color blend(Color a, Color b, float t) {
        int r = Math.round(a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        return new Color(r, g, bl);
    }

    public static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    /** Makes the pop-up dialogs match the dark theme. */
    public static void install() {
        UIManager.put("OptionPane.background", new ColorUIResource(PANEL));
        UIManager.put("Panel.background", new ColorUIResource(PANEL));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(WHITE));
        UIManager.put("OptionPane.messageFont", new FontUIResource(font(Font.PLAIN, 15)));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(font(Font.BOLD, 13)));
        UIManager.put("Button.background", new ColorUIResource(TURQUOISE));
        UIManager.put("Button.foreground", new ColorUIResource(BACKGROUND));
        UIManager.put("Button.select", new ColorUIResource(Theme.blend(TURQUOISE, Color.BLACK, 0.2f)));
        UIManager.put("Button.focus", new ColorUIResource(PANEL));
        UIManager.put("ToolTip.background", new ColorUIResource(PANEL_LIGHT));
        UIManager.put("ToolTip.foreground", new ColorUIResource(WHITE));
    }
}
