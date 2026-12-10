package model;

import java.time.LocalDate;

public class Medicine {
    public static final int LOW_STOCK_LIMIT = 10;
    public static final int EXPIRY_WARNING_DAYS = 30;

    private final String name;
    private final String category;
    private final double price;
    private final int quantity;
    private final LocalDate expiryDate;

    public Medicine(String name, String category, double price, int quantity, LocalDate expiryDate) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public Medicine withQuantity(int newQuantity) {
        return new Medicine(name, category, price, newQuantity, expiryDate);
    }

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    public StockStatus getStatus() {
        if (isExpired()) {
            return StockStatus.EXPIRED;
        }
        if (quantity == 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        if (expiryDate.isBefore(LocalDate.now().plusDays(EXPIRY_WARNING_DAYS))) {
            return StockStatus.EXPIRES_SOON;
        }
        if (quantity < LOW_STOCK_LIMIT) {
            return StockStatus.LOW_STOCK;
        }
        return StockStatus.OK;
    }

    public String toCsvLine() {
        return name + "," + category + "," + price + "," + quantity + "," + expiryDate;
    }

    public static Medicine fromCsvLine(String line) {
        String[] p = line.split(",");
        return new Medicine(p[0], p[1], Double.parseDouble(p[2]), Integer.parseInt(p[3]), LocalDate.parse(p[4]));
    }
}
