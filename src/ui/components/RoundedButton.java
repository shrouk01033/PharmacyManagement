package ui.components;

import ui.Theme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.SwingConstants;

public class RoundedButton extends JButton {
    public enum Style { PRIMARY, SECONDARY, NAV }

    private final Style style;
    private boolean active = false;

    public RoundedButton(String text, Style style) {
        super(text);
        this.style = style;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        if (style == Style.NAV) {
            setFont(Theme.SIDEBAR_FONT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setMargin(new Insets(0, 36, 0, 14));
        } else {
            setFont(Theme.BUTTON_FONT);
            setMargin(new Insets(0, 18, 0, 18));
        }
        updateTextColor();
    }

    public void setActive(boolean active) {
        this.active = active;
        updateTextColor();
        repaint();
    }

    private void updateTextColor() {
        if (style == Style.PRIMARY) {
            setForeground(Theme.BUTTON_TEXT);
        } else if (style == Style.SECONDARY) {
            setForeground(Theme.BUTTON_SECONDARY_TEXT);
        } else {
            setForeground(active ? Theme.SIDEBAR_SELECTED_TEXT : Theme.SIDEBAR_TEXT);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        return new Dimension(size.width, style == Style.NAV ? 42 : Theme.BUTTON_HEIGHT);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        boolean hover = getModel().isRollover() || getModel().isPressed();
        if (style == Style.PRIMARY) {
            Color fill = hover ? Theme.ACCENT : Theme.BUTTON_BACKGROUND;
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, 12, 12);
        } else if (style == Style.SECONDARY) {
            g2.setColor(hover ? Theme.ACCENT_TINT : Theme.BUTTON_SECONDARY_BACKGROUND);
            g2.fillRoundRect(0, 0, w, h, 12, 12);
            g2.setColor(Theme.BUTTON_SECONDARY_BORDER);
            g2.drawRoundRect(0, 0, w, h, 12, 12);
        } else if (active) {
            g2.setColor(Theme.SIDEBAR_SELECTED_BACKGROUND);
            g2.fillRoundRect(0, 0, w, h, 12, 12);
        } else if (hover) {
            g2.setColor(Theme.PAGE_BACKGROUND);
            g2.fillRoundRect(0, 0, w, h, 12, 12);
        }
        if (style == Style.NAV) {
            g2.setColor(getForeground());
            drawIcon(g2, 14, (getHeight() - 16) / 2);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    // Small 16x16 icon for each sidebar item, drawn with shapes (no image files).
    private void drawIcon(Graphics2D g2, int x, int y) {
        g2.setStroke(new java.awt.BasicStroke(1.8f));
        String name = getText();
        if (name.equals("Overview")) {
            g2.drawRoundRect(x, y, 6, 6, 2, 2);
            g2.drawRoundRect(x + 9, y, 6, 6, 2, 2);
            g2.drawRoundRect(x, y + 9, 6, 6, 2, 2);
            g2.drawRoundRect(x + 9, y + 9, 6, 6, 2, 2);
        } else if (name.equals("Medicines")) {
            java.awt.geom.AffineTransform old = g2.getTransform();
            g2.rotate(Math.toRadians(-45), x + 8, y + 8);
            g2.drawRoundRect(x - 1, y + 3, 17, 9, 9, 9);
            g2.drawLine(x + 7, y + 3, x + 7, y + 12);
            g2.setTransform(old);
        } else {
            g2.drawRoundRect(x + 1, y, 13, 15, 3, 3);
            g2.drawLine(x + 4, y + 5, x + 11, y + 5);
            g2.drawLine(x + 4, y + 9, x + 11, y + 9);
        }
    }
}
