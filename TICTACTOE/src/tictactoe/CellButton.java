package tictactoe;



import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/**
 * One board cell. It draws its own X and O with smooth shapes, shows a faded
 * preview of the mark on hover, and a small number hint (1-9) for the keyboard.
 */
public class CellButton extends JButton {
    private static final long serialVersionUID = 1L;
    private static final int ARC = 30;

    private final int number;     // 1-9, matches the keyboard shortcut
    private char mark = ' ';
    private char previewMark = ' ';
    private boolean winning;
    private boolean lastMove;
    private boolean hover;

    public CellButton(int number) {
        this.number = number;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        getAccessibleContext().setAccessibleName("Cell " + number);

        // MouseListener: hover highlight and preview.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public void setMark(char mark) {
        this.mark = mark;
        repaint();
    }

    public void setPreviewMark(char previewMark) {
        this.previewMark = previewMark;
    }

    public void setWinning(boolean winning) {
        this.winning = winning;
        repaint();
    }

    public void setLastMove(boolean lastMove) {
        this.lastMove = lastMove;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h);
        boolean playable = isEnabled() && mark == ' ';

        Color background = Theme.PANEL;
        if (winning) {
            background = Theme.WIN_COLOR;
        } else if (playable && hover) {
            background = Theme.PANEL_LIGHT;
        }
        g2.setColor(background);
        g2.fillRoundRect(0, 0, w, h, ARC, ARC);

        if (lastMove && !winning) {
            g2.setColor(Theme.withAlpha(Theme.markColor(mark), 110));
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(2, 2, w - 5, h - 5, ARC, ARC);
        }

        if (mark != ' ') {
            drawMark(g2, mark, winning ? Theme.WHITE : Theme.markColor(mark), w, h, size);
        } else if (playable && hover && previewMark != ' ') {
            drawMark(g2, previewMark, Theme.withAlpha(Theme.markColor(previewMark), 90), w, h, size);
        } else if (playable) {
            g2.setFont(Theme.font(java.awt.Font.BOLD, Math.max(11, size / 11)));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.withAlpha(Theme.LIGHT, 70));
            g2.drawString(String.valueOf(number), 14, 14 + fm.getAscent());
        }
        g2.dispose();
    }

    private void drawMark(Graphics2D g2, char symbol, Color color, int w, int h, int size) {
        float cx = w / 2f;
        float cy = h / 2f;
        float r = size * 0.22f;

        g2.setColor(color);
        g2.setStroke(new BasicStroke(size * 0.095f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if (symbol == 'X') {
            g2.drawLine(Math.round(cx - r), Math.round(cy - r), Math.round(cx + r), Math.round(cy + r));
            g2.drawLine(Math.round(cx - r), Math.round(cy + r), Math.round(cx + r), Math.round(cy - r));
        } else {
            float rr = r * 1.1f;
            g2.drawOval(Math.round(cx - rr), Math.round(cy - rr), Math.round(rr * 2), Math.round(rr * 2));
        }
    }
}
