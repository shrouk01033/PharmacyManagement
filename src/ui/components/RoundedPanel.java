package ui.components;

import ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

// A white card with rounded corners, a hairline border and a soft shadow.
public class RoundedPanel extends JPanel {
    private static final int SHADOW = 3;

    public RoundedPanel(LayoutManager layout, int padding) {
        super(layout);
        setOpaque(false);
        int side = padding + SHADOW;
        setBorder(BorderFactory.createEmptyBorder(padding + 1, side, padding + SHADOW * 2, side));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int x = SHADOW;
        int y = 1;
        int w = getWidth() - SHADOW * 2;
        int h = getHeight() - SHADOW * 2 - 2;
        int r = Theme.CARD_RADIUS;
        // three stacked, almost transparent rounded rectangles make the soft shadow
        g2.setColor(new Color(15, 23, 42, 8));
        for (int i = 1; i <= SHADOW; i++) {
            g2.fillRoundRect(x - i, y - i + 2, w + 2 * i, h + 2 * i, r + i, r + i);
        }
        g2.setColor(Theme.PANEL_BACKGROUND);
        g2.fillRoundRect(x, y, w, h, r, r);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(x, y, w - 1, h - 1, r, r);
        g2.dispose();
        super.paintComponent(g);
    }
}
