package ui;

import inventory.PharmacyInventory;
import model.Medicine;
import model.SaleRecord;
import storage.InventoryStorage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class PharmacyApp {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Using the default look and feel");
        }
        Theme.installDefaults();
        InventoryStorage storage = new InventoryStorage();
        PharmacyInventory inventory = new PharmacyInventory();
        if (!storage.hasSavedData()) {
            addFirstRunSampleData(storage);
        }
        for (Medicine medicine : storage.loadMedicines()) {
            inventory.add(medicine);
        }
        for (SaleRecord sale : storage.loadSales()) {
            inventory.addSaleRecord(sale);
        }
        SwingUtilities.invokeLater(() -> {
            PharmacyFrame frame = new PharmacyFrame(inventory, storage);
            frame.setVisible(true);
        });
    }

    // First run only (no medicines.csv yet): create a sample dataset and save it through
    // the normal save path, so the files exist afterwards and the loading code in main
    // reads them like any other run. Delete the two CSV files to get it again.
    // The expiry dates are relative to today, so the statuses stay correct whenever it runs.
    // Note: the Add dialog refuses expired medicines, so this seed is the only source of
    // the "Expired" rows.
    private static void addFirstRunSampleData(InventoryStorage storage) {
        PharmacyInventory inventory = new PharmacyInventory();
        LocalDate today = LocalDate.now();
        inventory.add(new Medicine("Paracetamol 500mg", "Painkiller", 12.50, 120, today.plusDays(427)));
        inventory.add(new Medicine("Amoxicillin 250mg", "Antibiotic", 47.50, 45, today.plusDays(274)));
        inventory.add(new Medicine("Vitamin C 1000mg", "Vitamins", 60.00, 80, today.plusDays(609)));
        inventory.add(new Medicine("Omeprazole 20mg", "Stomach", 55.00, 34, today.plusDays(320)));
        inventory.add(new Medicine("Metformin 500mg", "Diabetes", 38.00, 60, today.plusDays(407)));
        inventory.add(new Medicine("Cetirizine 10mg", "Allergy", 22.00, 52, today.plusDays(363)));
        inventory.add(new Medicine("Ibuprofen 400mg", "Painkiller", 18.75, 6, today.plusDays(335)));
        inventory.add(new Medicine("Cough Syrup", "Cold & Flu", 32.00, 4, today.plusDays(165)));
        inventory.add(new Medicine("Vitamin D3 5000IU", "Vitamins", 75.00, 9, today.plusDays(462)));
        inventory.add(new Medicine("Insulin Pen", "Diabetes", 210.00, 0, today.plusDays(182)));
        inventory.add(new Medicine("Saline Solution 500ml", "First aid", 25.00, 0, today.plusDays(261)));
        inventory.add(new Medicine("Amoxicillin Syrup", "Antibiotic", 42.00, 25, today.plusDays(18)));
        inventory.add(new Medicine("Eye Drops", "Eye care", 34.00, 18, today.plusDays(26)));
        inventory.add(new Medicine("Aspirin 100mg", "Painkiller", 9.00, 15, today.plusDays(-20)));
        inventory.add(new Medicine("Antiseptic Cream", "First aid", 29.00, 3, today.plusDays(-35)));

        // {days ago, index in the list above, quantity}: 20 sales over the last 7 days, 3 today
        int[][] sales = {
            {6, 0, 10},
            {6, 6, 4},
            {5, 2, 2},
            {5, 0, 8},
            {4, 1, 3},
            {4, 5, 6},
            {4, 3, 2},
            {3, 0, 7},
            {3, 4, 3},
            {3, 7, 2},
            {2, 2, 3},
            {2, 1, 2},
            {2, 8, 1},
            {1, 0, 9},
            {1, 5, 5},
            {1, 3, 3},
            {1, 6, 2},
            {0, 0, 5},
            {0, 2, 3},
            {0, 1, 1}
        };
        List<Medicine> medicines = inventory.getAll();
        for (int i = 0; i < sales.length; i++) {
            Medicine medicine = medicines.get(sales[i][1]);
            LocalDateTime time = LocalDateTime.of(today.minusDays(sales[i][0]), LocalTime.of(9 + i / 3, 5 + i * 2));
            if (time.isAfter(LocalDateTime.now())) {
                time = LocalDateTime.now().minusMinutes(i + 1);
            }
            inventory.addSaleRecord(new SaleRecord(time, medicine.getName(), sales[i][2],
                    sales[i][2] * medicine.getPrice()));
        }
        storage.saveAsync(inventory.medicineLines(), inventory.salesLines()).join();
    }
}
