package ui.listeners;

import inventory.PharmacyInventory;
import ui.PharmacyFrame;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SearchListener implements ActionListener {
    private final PharmacyFrame frame;
    private final PharmacyInventory inventory;

    public SearchListener(PharmacyFrame frame, PharmacyInventory inventory) {
        this.frame = frame;
        this.inventory = inventory;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            frame.showView(PharmacyFrame.MEDICINES);
            String text = frame.getSearchText();
            if (text.isEmpty()) {
                frame.refreshAll();
                frame.setStatus("Showing all medicines");
                return;
            }
            frame.showMedicines(inventory.search(text));
            frame.setStatus(frame.getVisibleMedicines().size() + " medicine(s) match \"" + text + "\"");
        } catch (IllegalArgumentException ex) {
            frame.showError(ex.getMessage());
        }
    }
}
