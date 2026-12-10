package ui.listeners;

import inventory.PharmacyInventory;
import ui.PharmacyFrame;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CheckoutListener implements ActionListener {
    private final PharmacyFrame frame;
    private final PharmacyInventory inventory;

    public CheckoutListener(PharmacyFrame frame, PharmacyInventory inventory) {
        this.frame = frame;
        this.inventory = inventory;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            double total = inventory.checkout(frame.getCart());
            frame.clearCart();
            frame.refreshAll();
            frame.saveInBackground(String.format("Sale completed, total %.2f", total));
        } catch (IllegalArgumentException ex) {
            frame.showError(ex.getMessage());
        }
    }
}
