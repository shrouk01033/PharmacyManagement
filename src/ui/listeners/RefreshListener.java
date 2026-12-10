package ui.listeners;

import inventory.PharmacyInventory;
import ui.PharmacyFrame;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RefreshListener implements ActionListener {
    private final PharmacyFrame frame;
    private final PharmacyInventory inventory;

    public RefreshListener(PharmacyFrame frame, PharmacyInventory inventory) {
        this.frame = frame;
        this.inventory = inventory;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            frame.clearSearch();
            frame.refreshAll();
            frame.setStatus("Refreshed");
        } catch (IllegalArgumentException ex) {
            frame.showError(ex.getMessage());
        }
    }
}
