package ui.components;

import ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

// Text field with padding and a rounded hairline border that turns teal while it has focus.
public class FormField extends JTextField {
    public FormField() {
        setOpaque(false);
        setFont(Theme.BASE_FONT);
        setForeground(Theme.TEXT);
        setCaretColor(Theme.PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        setPreferredSize(new Dimension(300, Theme.BUTTON_HEIGHT));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.PANEL_BACKGROUND);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean focused = isFocusOwner();
        g2.setColor(focused ? Theme.PRIMARY : Theme.BORDER);
        g2.setStroke(new java.awt.BasicStroke(focused ? 2f : 1f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.dispose();
    }
}
