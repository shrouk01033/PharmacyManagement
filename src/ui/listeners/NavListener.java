package ui.listeners;

import ui.PharmacyFrame;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class NavListener implements ActionListener {
    private final PharmacyFrame frame;
    private final String viewName;

    public NavListener(PharmacyFrame frame, String viewName) {
        this.frame = frame;
        this.viewName = viewName;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        frame.showView(viewName);
    }
}
