package ui.panels;

import model.StockStatus;
import ui.Theme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;

public class StockDonutPanel extends JPanel {
    private int[] counts = new int[StockStatus.values().length];

    public StockDonutPanel() {
        setBackground(Theme.PANEL_BACKGROUND);
        setOpaque(false);
    }

    public void setCounts(int[] counts) {
        this.counts = counts;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int total = 0;
        for (int c : counts) {
            total += c;
        }
        int thickness = 16;
        int size = Math.min(getHeight() - 20, 116);
        int x = 8;
        int y = (getHeight() - size) / 2;
        Arc2D.Double ring = new Arc2D.Double(x + thickness / 2.0, y + thickness / 2.0,
                size - thickness, size - thickness, 90, 360, Arc2D.OPEN);
        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.CHART_TRACK);
        g2.draw(ring);

        double start = 90;
        StockStatus[] statuses = StockStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            if (counts[i] == 0) {
                continue;
            }
            double extent = -360.0 * counts[i] / total;
            Arc2D.Double slice = new Arc2D.Double(x + thickness / 2.0, y + thickness / 2.0,
                    size - thickness, size - thickness, start, extent, Arc2D.OPEN);
            g2.setColor(statuses[i].getColor());
            g2.draw(slice);
            start += extent;
        }

        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.CARD_VALUE_FONT);
        FontMetrics big = g2.getFontMetrics();
        String totalText = String.valueOf(total);
        g2.drawString(totalText, x + (size - big.stringWidth(totalText)) / 2, y + size / 2 + 4);
        g2.setColor(Theme.MUTED_TEXT);
        g2.setFont(Theme.SMALL_FONT);
        FontMetrics small = g2.getFontMetrics();
        g2.drawString("medicines", x + (size - small.stringWidth("medicines")) / 2, y + size / 2 + 22);

        int legendX = x + size + 18;
        int legendY = (getHeight() - statuses.length * 28) / 2 + 14;
        g2.setFont(Theme.BOLD_FONT);
        int countWidth = g2.getFontMetrics().stringWidth("00");
        int labelWidth = getWidth() - 8 - countWidth - 10 - (legendX + 16);
        for (int i = 0; i < statuses.length; i++) {
            int rowY = legendY + i * 28;
            g2.setColor(statuses[i].getColor());
            g2.fillOval(legendX, rowY - 10, 10, 10);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.CARD_LABEL_FONT);
            g2.drawString(fit(g2.getFontMetrics(), statuses[i].getLabel(), labelWidth), legendX + 16, rowY);
            String count = String.valueOf(counts[i]);
            g2.setFont(Theme.BOLD_FONT);
            g2.drawString(count, getWidth() - 8 - g2.getFontMetrics().stringWidth(count), rowY);
        }
        g2.dispose();
    }

    // Cuts the text and adds "..." when it is wider than the space we have.
    private String fit(FontMetrics metrics, String text, int maxWidth) {
        if (metrics.stringWidth(text) <= maxWidth) {
            return text;
        }
        String cut = text;
        while (cut.length() > 1 && metrics.stringWidth(cut + "...") > maxWidth) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "...";
    }
}
