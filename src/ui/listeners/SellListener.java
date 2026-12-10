package ui.listeners;

import inventory.PharmacyInventory;
import model.CartItem;
import model.Medicine;
import ui.PharmacyFrame;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class SellListener implements ActionListener {
    private final PharmacyFrame frame;
    private final PharmacyInventory inventory;

    public SellListener(PharmacyFrame frame, PharmacyInventory inventory) {
        this.frame = frame;
        this.inventory = inventory;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            Medicine selected = frame.getSelectedMedicine();
            if (selected == null) {
                throw new IllegalArgumentException("Select a medicine in the table first");
            }
            Integer quantity = frame.askQuantity(selected.getName());
            if (quantity == null) {
                return;
            }
            List<CartItem> oneItem = new ArrayList<>();
            oneItem.add(new CartItem(selected.getName(), quantity, selected.getPrice()));
            double total = inventory.checkout(oneItem);
            frame.refreshAll();
            frame.saveInBackground(String.format("Sold %d x %s for %.2f", quantity, selected.getName(), total));
        } catch (IllegalArgumentException ex) {
            frame.showError(ex.getMessage());
        }
    }
}
