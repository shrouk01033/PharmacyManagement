package inventory;

import model.CartItem;
import model.Medicine;
import model.SaleRecord;
import model.StockStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.temporal.ChronoUnit;

public class PharmacyInventory {
    private final ArrayList<Medicine> medicines = new ArrayList<>();
    private final HashMap<String, Medicine> byName = new HashMap<>();
    private final ArrayList<SaleRecord> sales = new ArrayList<>();

    private String keyOf(String name) {
        return name.trim().toLowerCase();
    }

    public void add(Medicine medicine) {
        String key = keyOf(medicine.getName());
        if (byName.containsKey(key)) {
            throw new IllegalArgumentException("A medicine named \"" + medicine.getName() + "\" already exists");
        }
        medicines.add(medicine);
        byName.put(key, medicine);
    }

    public Medicine find(String name) {
        return byName.get(keyOf(name));
    }

    public void update(String oldName, Medicine updated) {
        Medicine old = find(oldName);
        if (old == null) {
            throw new IllegalArgumentException("Medicine \"" + oldName + "\" was not found");
        }
        String newKey = keyOf(updated.getName());
        if (!newKey.equals(keyOf(oldName)) && byName.containsKey(newKey)) {
            throw new IllegalArgumentException("A medicine named \"" + updated.getName() + "\" already exists");
        }
        medicines.set(medicines.indexOf(old), updated);
        byName.remove(keyOf(oldName));
        byName.put(newKey, updated);
    }

    public void remove(String name) {
        Medicine old = find(name);
        if (old == null) {
            throw new IllegalArgumentException("Medicine \"" + name + "\" was not found");
        }
        medicines.remove(old);
        byName.remove(keyOf(name));
    }

    public List<Medicine> search(String text) {
        String wanted = keyOf(text);
        List<Medicine> result = new ArrayList<>();
        for (Medicine m : medicines) {
            if (m.getName().toLowerCase().contains(wanted)) {
                result.add(m);
            }
        }
        return result;
    }

    public void checkStockForSale(String name, int quantity) {
        Medicine medicine = find(name);
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine \"" + name + "\" was not found");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        if (medicine.isExpired()) {
            throw new IllegalArgumentException(medicine.getName() + " is expired and cannot be sold");
        }
        if (quantity > medicine.getQuantity()) {
            throw new IllegalArgumentException("Only " + medicine.getQuantity() + " of " + medicine.getName()
                    + " in stock, cannot sell " + quantity);
        }
    }

    public double checkout(List<CartItem> cart) {
        if (cart.isEmpty()) {
            throw new IllegalArgumentException("The cart is empty");
        }
        for (CartItem item : cart) {
            checkStockForSale(item.getName(), item.getQuantity());
        }
        double total = 0;
        LocalDateTime now = LocalDateTime.now().withNano(0);
        for (CartItem item : cart) {
            Medicine medicine = find(item.getName());
            Medicine after = medicine.withQuantity(medicine.getQuantity() - item.getQuantity());
            medicines.set(medicines.indexOf(medicine), after);
            byName.put(keyOf(item.getName()), after);
            double amount = medicine.getPrice() * item.getQuantity();
            sales.add(new SaleRecord(now, medicine.getName(), item.getQuantity(), amount));
            total += amount;
        }
        return total;
    }

    public void addSaleRecord(SaleRecord record) {
        sales.add(record);
    }

    public List<SaleRecord> todaysSales() {
        List<SaleRecord> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (SaleRecord s : sales) {
            if (s.getTime().toLocalDate().equals(today)) {
                result.add(s);
            }
        }
        return result;
    }

    public List<SaleRecord> latestSales(int count) {
        int from = Math.max(0, sales.size() - count);
        List<SaleRecord> result = new ArrayList<>(sales.subList(from, sales.size()));
        java.util.Collections.reverse(result);
        return result;
    }

    public double[] salesPerDay(int days) {
        double[] totals = new double[days];
        LocalDate today = LocalDate.now();
        for (SaleRecord s : sales) {
            long daysAgo = ChronoUnit.DAYS.between(s.getTime().toLocalDate(), today);
            if (daysAgo >= 0 && daysAgo < days) {
                totals[days - 1 - (int) daysAgo] += s.getAmount();
            }
        }
        return totals;
    }

    public List<Map.Entry<String, Integer>> topSelling(int count) {
        HashMap<String, Integer> soldByName = new HashMap<>();
        for (SaleRecord s : sales) {
            soldByName.merge(s.getMedicineName(), s.getQuantity(), Integer::sum);
        }
        List<Map.Entry<String, Integer>> ranked = new ArrayList<>(soldByName.entrySet());
        ranked.sort((a, b) -> b.getValue() - a.getValue());
        return new ArrayList<>(ranked.subList(0, Math.min(count, ranked.size())));
    }

    public double todaysTotal() {
        double total = 0;
        for (SaleRecord s : todaysSales()) {
            total += s.getAmount();
        }
        return total;
    }

    public int countWithStatus(StockStatus status) {
        int count = 0;
        for (Medicine m : medicines) {
            if (m.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    public int[] statusCounts() {
        int[] counts = new int[StockStatus.values().length];
        for (Medicine m : medicines) {
            counts[m.getStatus().ordinal()]++;
        }
        return counts;
    }

    public int size() {
        return medicines.size();
    }

    public List<Medicine> getAll() {
        return new ArrayList<>(medicines);
    }

    public List<String> medicineLines() {
        List<String> lines = new ArrayList<>();
        for (Medicine m : medicines) {
            lines.add(m.toCsvLine());
        }
        return lines;
    }

    public List<String> salesLines() {
        List<String> lines = new ArrayList<>();
        for (SaleRecord s : sales) {
            lines.add(s.toCsvLine());
        }
        return lines;
    }
}
