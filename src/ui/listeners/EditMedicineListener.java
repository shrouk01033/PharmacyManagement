package ui.listeners;

import inventory.PharmacyInventory;
import model.Medicine;
import ui.MedicineDialog;
import ui.PharmacyFrame;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class EditMedicineListener implements ActionListener {
    private final PharmacyFrame frame;
    private final PharmacyInventory inventory;

    public EditMedicineListener(PharmacyFrame frame, PharmacyInventory inventory) {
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
            MedicineDialog dialog = new MedicineDialog(frame, "Edit Medicine", selected);
            dialog.setVisible(true);
            Medicine updated = dialog.getResult();
            if (updated == null) {
                return;
            }
            inventory.update(selected.getName(), updated);
            frame.refreshAll();
            frame.saveInBackground("Updated " + updated.getName());
        } catch (IllegalArgumentException ex) {
            frame.showError(ex.getMessage());
        }
    }
}
