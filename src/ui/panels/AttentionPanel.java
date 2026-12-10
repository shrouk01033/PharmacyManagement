package ui.panels;

import model.Medicine;
import ui.Theme;

import javax.swing.JPanel;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

public class AttentionPanel extends JPanel {
    private List<Medicine> medicines = new ArrayList<>();

    public AttentionPanel() {
        setOpaque(false);
    }

    public void setMedicines(List<Medicine> medicines) {
        this.medicines = medicines;
        repaint();
    }

    private String describe(Medicine m) {
        switch (m.getStatus()) {
            case LOW_STOCK:
                return "Low stock, " + m.getQuantity() + " left";
            case OUT_OF_STOCK:
                return "Out of stock";
            case EXPIRES_SOON:
                return "Expires " + m.getExpiryDate();
            default:
                return "Expired " + m.getExpiryDate();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (medicines.isEmpty()) {
            g2.setFont(Theme.BASE_FONT);
            g2.setColor(Theme.MUTED_TEXT);
            g2.drawString("Everything is in good shape", 4, 22);
            g2.dispose();
            return;
        }
        int rowHeight = 32;
        int fit = Math.max(1, getHeight() / rowHeight);
        int shown = medicines.size() > fit ? fit - 1 : medicines.size();
        for (int i = 0; i < shown; i++) {
            Medicine m = medicines.get(i);
            int y = i * rowHeight + 20;
            g2.setColor(m.getStatus().getColor());
            g2.fillOval(4, y - 10, 10, 10);
            g2.setFont(Theme.BOLD_FONT);
            g2.setColor(Theme.TEXT);
            g2.drawString(m.getName(), 24, y);
            g2.setFont(Theme.CARD_LABEL_FONT);
            g2.setColor(Theme.MUTED_TEXT);
            FontMetrics fm = g2.getFontMetrics();
            String text = describe(m);
            g2.drawString(text, getWidth() - 4 - fm.stringWidth(text), y);
        }
        if (shown < medicines.size()) {
            g2.setFont(Theme.CARD_LABEL_FONT);
            g2.setColor(Theme.MUTED_TEXT);
            g2.drawString("+ " + (medicines.size() - shown) + " more", 24, shown * rowHeight + 20);
        }
        g2.dispose();
    }
}
