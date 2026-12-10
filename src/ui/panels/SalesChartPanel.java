package ui.panels;

import ui.Theme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class SalesChartPanel extends JPanel {
    private String[] labels = new String[0];
    private double[] values = new double[0];

    public SalesChartPanel() {
        setBackground(Theme.PANEL_BACKGROUND);
    }

    public void setData(String[] labels, double[] values) {
        this.labels = labels;
        this.values = values;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (values.length == 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int left = 10;
        int right = 10;
        int top = 24;
        int bottom = 26;
        int chartWidth = getWidth() - left - right;
        int chartHeight = getHeight() - top - bottom;
        int baseline = top + chartHeight;

        double max = 0;
        for (double v : values) {
            max = Math.max(max, v);
        }
        if (max == 0) {
            max = 1;
        }

        g2.setColor(Theme.BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(left, baseline, left + chartWidth, baseline);

        int slot = chartWidth / values.length;
        int barWidth = slot * 6 / 10;
        g2.setFont(Theme.SMALL_FONT);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < values.length; i++) {
            int barHeight = (int) Math.round(values[i] / max * chartHeight);
            int x = left + i * slot + (slot - barWidth) / 2;
            int y = baseline - barHeight;
            boolean last = i == values.length - 1;
            g2.setColor(last ? Theme.CHART_BAR_ACCENT : Theme.CHART_BAR);
            g2.fillRoundRect(x, y, barWidth, barHeight, 6, 6);

            String value = String.format("%.0f", values[i]);
            g2.setColor(Theme.TEXT);
            g2.drawString(value, x + (barWidth - fm.stringWidth(value)) / 2, y - 5);

            g2.setColor(Theme.MUTED_TEXT);
            g2.drawString(labels[i], x + (barWidth - fm.stringWidth(labels[i])) / 2, baseline + 16);
        }
        g2.dispose();
    }
}
