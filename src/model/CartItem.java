package model;

public class CartItem {
    private final String name;
    private final int quantity;
    private final double unitPrice;

    public CartItem(String name, int quantity, double unitPrice) {
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getLineTotal() {
        return unitPrice * quantity;
    }

    public CartItem withQuantity(int newQuantity) {
        return new CartItem(name, newQuantity, unitPrice);
    }
}
