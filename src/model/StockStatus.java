package model;

import ui.Theme;

import java.awt.Color;

public enum StockStatus {
    OK("OK", Theme.STATUS_OK),
    LOW_STOCK("Low stock", Theme.STATUS_LOW),
    EXPIRES_SOON("Expires soon", Theme.STATUS_SOON),
    OUT_OF_STOCK("Out of stock", Theme.STATUS_OUT),
    EXPIRED("Expired", Theme.STATUS_EXPIRED);

    private final String label;
    private final Color color;

    StockStatus(String label, Color color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() {
        return label;
    }

    public Color getColor() {
        return color;
    }
}
