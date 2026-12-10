package ui.components;

import ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

public class HeaderRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
        label.setFont(Theme.TABLE_HEADER_FONT);
        label.setForeground(Theme.TABLE_HEADER_TEXT);
        label.setBackground(Theme.TABLE_HEADER_BACKGROUND);
        label.setOpaque(true);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.HAIRLINE),
                BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        label.setHorizontalAlignment(JLabel.LEFT);
        return label;
    }
}
