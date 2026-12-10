package ui.components;

import ui.Theme;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Small "avatar + name" chip on the right of the header.
public class UserChip extends JComponent {
    private final String name;

    public UserChip(String name) {
        this.name = name;
        setPreferredSize(new Dimension(150, 40));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int h = getHeight();
        g2.setColor(Theme.PAGE_BACKGROUND);
        g2.fillRoundRect(0, 0, getWidth() - 1, h - 1, h, h);
        g2.setColor(Theme.PALE_MINT);
        g2.fillOval(4, 4, h - 8, h - 8);
        g2.setColor(Theme.PRIMARY);
        g2.setFont(Theme.heading(14));
        FontMetrics fm = g2.getFontMetrics();
        String initial = name.substring(0, 1);
        g2.drawString(initial, 4 + (h - 8 - fm.stringWidth(initial)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.font(java.awt.Font.PLAIN, 14));
        g2.drawString(name, h + 4, (h + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
        g2.dispose();
    }
}
