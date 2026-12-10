package ui.components;

import ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

public class RowRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.HAIRLINE),
                BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        label.setForeground(Theme.TEXT);
        if (isSelected) {
            label.setBackground(Theme.ROW_SELECTED);
        } else {
            label.setBackground(row % 2 == 0 ? Theme.PANEL_BACKGROUND : Theme.ROW_ALTERNATE);
        }
        return label;
    }
}
