package ui;

import ui.components.HeaderRenderer;
import ui.components.RowRenderer;

import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Dimension;

public class Ui {
    public static Color tint(Color color, double amount) {
        int r = (int) Math.round(color.getRed() + (255 - color.getRed()) * amount);
        int g = (int) Math.round(color.getGreen() + (255 - color.getGreen()) * amount);
        int b = (int) Math.round(color.getBlue() + (255 - color.getBlue()) * amount);
        return new Color(r, g, b);
    }

    public static void styleField(JTextField field) {
        field.setFont(Theme.BASE_FONT);
        field.setForeground(Theme.TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, Theme.BUTTON_HEIGHT));
    }

    public static void styleTable(JTable table) {
        table.setFont(Theme.TABLE_FONT);
        table.setRowHeight(Theme.ROW_HEIGHT);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(Theme.PANEL_BACKGROUND);
        table.setSelectionBackground(Theme.ROW_SELECTED);
        table.setSelectionForeground(Theme.TEXT);
        table.setDefaultRenderer(Object.class, new RowRenderer());
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setReorderingAllowed(false);
    }

    public static JScrollPane scroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.PANEL_BACKGROUND);
        return scroll;
    }

    // Preferred widths per column; the Item column gets the big number so names are not cut.
    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }
}
