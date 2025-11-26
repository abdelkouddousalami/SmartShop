package org.example.smartshop.enums;

import lombok.Getter;

@Getter
public enum CustomerTier {
    BASIC(0, 0, 0.0),
    SILVER(3, 1000, 0.05),
    GOLD(10, 5000, 0.10),
    PLATINUM(20, 15000, 0.15);

    private final int minOrders;
    private final double minAmount;
    private final double discountRate;

    CustomerTier(int minOrders, double minAmount, double discountRate) {
        this.minOrders = minOrders;
        this.minAmount = minAmount;
        this.discountRate = discountRate;
    }

    public double getMinThreshold() {
        return switch (this) {
            case SILVER -> 500;
            case GOLD -> 800;
            case PLATINUM -> 1200;
            default -> 0;
        };
    }
}