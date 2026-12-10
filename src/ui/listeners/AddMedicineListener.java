package ui.listeners;

import inventory.PharmacyInventory;
import model.Medicine;
import ui.MedicineDialog;
import ui.PharmacyFrame;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AddMedicineListener implements ActionListener {
    private final PharmacyFrame frame;
    private final PharmacyInventory inventory;

    public AddMedicineListener(PharmacyFrame frame, PharmacyInventory inventory) {
        this.frame = frame;
        this.inventory = inventory;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            MedicineDialog dialog = new MedicineDialog(frame, "Add Medicine", null);
            dialog.setVisible(true);
            Medicine medicine = dialog.getResult();
            if (medicine == null) {
                return;
            }
            if (medicine.isExpired()) {
                throw new IllegalArgumentException("Cannot add a medicine that is already expired");
            }
            inventory.add(medicine);
            frame.refreshAll();
            frame.saveInBackground("Added " + medicine.getName());
        } catch (IllegalArgumentException ex) {
            frame.showError(ex.getMessage());
        }
    }
}
