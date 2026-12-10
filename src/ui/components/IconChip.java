package ui.components;

import ui.Ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;

public class IconChip extends JComponent {
    public enum Shape { CIRCLE, ROUNDED_RECT, TRIANGLE, BARS }

    private final Color color;
    private final Shape shape;

    public IconChip(Color color, Shape shape) {
        this.color = color;
        this.shape = shape;
        setPreferredSize(new Dimension(40, 40));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Ui.tint(color, 0.88));
        g2.fillRoundRect(0, 0, 40, 40, 12, 12);
        g2.setColor(color);
        switch (shape) {
            case CIRCLE:
                g2.fillOval(11, 11, 18, 18);
                break;
            case ROUNDED_RECT:
                g2.fillRoundRect(11, 11, 18, 18, 6, 6);
                break;
            case TRIANGLE:
                g2.fillPolygon(new Polygon(new int[]{20, 30, 10}, new int[]{10, 29, 29}, 3));
                break;
            default:
                g2.fillRoundRect(10, 20, 5, 10, 2, 2);
                g2.fillRoundRect(18, 14, 5, 16, 2, 2);
                g2.fillRoundRect(26, 9, 5, 21, 2, 2);
        }
        g2.dispose();
    }
}
