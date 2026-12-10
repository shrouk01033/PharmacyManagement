package model;

import java.time.LocalDateTime;

public class SaleRecord {
    private final LocalDateTime time;
    private final String medicineName;
    private final int quantity;
    private final double amount;

    public SaleRecord(LocalDateTime time, String medicineName, int quantity, double amount) {
        this.time = time;
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.amount = amount;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAmount() {
        return amount;
    }

    public String toCsvLine() {
        return time + "," + medicineName + "," + quantity + "," + amount;
    }

    public static SaleRecord fromCsvLine(String line) {
        String[] p = line.split(",");
        return new SaleRecord(LocalDateTime.parse(p[0]), p[1], Integer.parseInt(p[2]), Double.parseDouble(p[3]));
    }
}
