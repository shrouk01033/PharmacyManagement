package ui.listeners;

import inventory.PharmacyInventory;
import model.Medicine;
import ui.PharmacyFrame;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DeleteMedicineListener implements ActionListener {
    private final PharmacyFrame frame;
    private final PharmacyInventory inventory;

    public DeleteMedicineListener(PharmacyFrame frame, PharmacyInventory inventory) {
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
            if (!frame.confirm("Delete " + selected.getName() + "?")) {
                return;
            }
            inventory.remove(selected.getName());
            frame.refreshAll();
            frame.saveInBackground("Deleted " + selected.getName());
        } catch (IllegalArgumentException ex) {
            frame.showError(ex.getMessage());
        }
    }
}
