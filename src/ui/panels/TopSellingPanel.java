package ui.panels;

import ui.Theme;

import javax.swing.JPanel;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TopSellingPanel extends JPanel {
    private List<Map.Entry<String, Integer>> items = new ArrayList<>();

    public TopSellingPanel() {
        setBackground(Theme.PANEL_BACKGROUND);
    }

    public void setItems(List<Map.Entry<String, Integer>> items) {
        this.items = items;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (items.isEmpty()) {
            g2.setFont(Theme.BASE_FONT);
            g2.setColor(Theme.MUTED_TEXT);
            g2.drawString("No sales yet", 10, 30);
            g2.dispose();
            return;
        }
        int rowHeight = 56;
        int width = getWidth() - 20;
        int best = items.get(0).getValue();
        for (int i = 0; i < items.size(); i++) {
            int y = 10 + i * rowHeight;
            String name = items.get(i).getKey();
            int sold = items.get(i).getValue();

            g2.setFont(Theme.BOLD_FONT);
            g2.setColor(Theme.TEXT);
            g2.drawString(name, 10, y + 14);

            g2.setFont(Theme.BASE_FONT);
            String qty = sold + " sold";
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.MUTED_TEXT);
            g2.drawString(qty, 10 + width - fm.stringWidth(qty), y + 14);

            g2.setColor(Theme.CHART_TRACK);
            g2.fillRoundRect(10, y + 24, width, 10, 10, 10);
            g2.setColor(i == 0 ? Theme.CHART_BAR_ACCENT : Theme.CHART_BAR);
            g2.fillRoundRect(10, y + 24, Math.max(10, width * sold / best), 10, 10, 10);
        }
        g2.dispose();
    }
}
