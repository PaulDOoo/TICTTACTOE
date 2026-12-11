package tictactoe;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/** A flat rounded button that lightens on hover and darkens when pressed. */
public class RoundedButton extends JButton {
    private static final long serialVersionUID = 1L;

    private Color fillColor;
    private boolean hover;
    private boolean pressed;

    public RoundedButton(String text, Color fillColor, Color textColor) {
        super(text);
        this.fillColor = fillColor;

        setForeground(textColor);
        setFont(Theme.font(java.awt.Font.BOLD, 15));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // MouseListener: hover and press feedback.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color c = fillColor;
        if (!isEnabled()) {
            c = Theme.blend(fillColor, Theme.BACKGROUND, 0.55f);
        } else if (pressed) {
            c = Theme.blend(fillColor, Color.BLACK, 0.15f);
        } else if (hover) {
            c = Theme.blend(fillColor, Color.WHITE, 0.14f);
        }

        g2.setColor(c);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        g2.dispose();

        super.paintComponent(g); // draws the text on top
    }
}
