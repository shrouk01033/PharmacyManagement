package ui.listeners;

import inventory.PharmacyInventory;
import model.CartItem;
import model.Medicine;
import ui.PharmacyFrame;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AddToCartListener implements ActionListener {
    private final PharmacyFrame frame;
    private final PharmacyInventory inventory;

    public AddToCartListener(PharmacyFrame frame, PharmacyInventory inventory) {
        this.frame = frame;
        this.inventory = inventory;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            String text = frame.getSaleSearchText();
            if (text.isEmpty()) {
                throw new IllegalArgumentException("Type the medicine name first");
            }
            Medicine medicine = inventory.find(text);
            if (medicine == null) {
                java.util.List<Medicine> matches = inventory.search(text);
                if (matches.size() != 1) {
                    throw new IllegalArgumentException(matches.isEmpty()
                            ? "No medicine matches \"" + text + "\""
                            : matches.size() + " medicines match \"" + text + "\", type more of the name");
                }
                medicine = matches.get(0);
            }
            int quantity = frame.readSaleQuantity();
            int alreadyInCart = frame.quantityInCart(medicine.getName());
            inventory.checkStockForSale(medicine.getName(), alreadyInCart + quantity);
            frame.putInCart(new CartItem(medicine.getName(), alreadyInCart + quantity, medicine.getPrice()));
            frame.clearSaleInputs();
        } catch (IllegalArgumentException ex) {
            frame.showError(ex.getMessage());
        }
    }
}
