package ui.components;

import model.Medicine;
import model.StockStatus;
import ui.PharmacyFrame;
import ui.Theme;
import ui.Ui;

import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class PillRenderer implements TableCellRenderer {
    private final PharmacyFrame frame;
    private final boolean quantityColumn;
    private final PillCell cell = new PillCell();

    public PillRenderer(PharmacyFrame frame, boolean quantityColumn) {
        this.frame = frame;
        this.quantityColumn = quantityColumn;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        Medicine medicine = frame.getVisibleMedicines().get(row);
        StockStatus status = medicine.getStatus();
        if (quantityColumn) {
            if (medicine.getQuantity() == 0) {
                status = StockStatus.OUT_OF_STOCK;
            } else if (medicine.getQuantity() < Medicine.LOW_STOCK_LIMIT) {
                status = StockStatus.LOW_STOCK;
            } else {
                status = StockStatus.OK;
            }
        }
        cell.rowColor = isSelected ? Theme.ROW_SELECTED : (row % 2 == 0 ? Theme.PANEL_BACKGROUND : Theme.ROW_ALTERNATE);
        cell.color = status.getColor();
        cell.text = String.valueOf(value);
        return cell;
    }

    private static class PillCell extends JComponent {
        java.awt.Color rowColor;
        java.awt.Color color;
        String text = "";

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(rowColor);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Theme.HAIRLINE);
            g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            g2.setFont(Theme.heading(12));
            FontMetrics fm = g2.getFontMetrics();
            int pillWidth = fm.stringWidth(text) + 22;
            int pillHeight = 22;
            int x = (getWidth() - pillWidth) / 2;
            int y = (getHeight() - pillHeight) / 2;
            g2.setColor(Ui.tint(color, 0.88));
            g2.fillRoundRect(x, y, pillWidth, pillHeight, pillHeight, pillHeight);
            g2.setColor(color);
            g2.drawString(text, x + 11, y + (pillHeight + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
