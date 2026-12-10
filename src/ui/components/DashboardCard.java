package ui.components;

import ui.Theme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

public class DashboardCard extends RoundedPanel {
    private final JLabel valueLabel = new JLabel("0");

    public DashboardCard(String title, Color color, IconChip.Shape shape) {
        super(new BorderLayout(14, 0), Theme.CARD_PADDING);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.CARD_LABEL_FONT);
        titleLabel.setForeground(Theme.MUTED_TEXT);
        valueLabel.setFont(Theme.CARD_VALUE_FONT);
        valueLabel.setForeground(Theme.TEXT);
        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(titleLabel);
        text.add(valueLabel);
        add(new IconChip(color, shape), BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
