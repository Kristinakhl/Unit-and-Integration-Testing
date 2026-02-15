package com.example.sales;

public class DiscountService {

    public double calculateLoyaltyDiscount(int loyaltyYears) {
        if (loyaltyYears >= 10) {
            return 0.15; // 15% скидка
        } else if (loyaltyYears >= 5) {
            return 0.10; // 10% скидка
        } else if (loyaltyYears >= 2) {
            return 0.05; // 5% скидка
        } else {
            return 0.0; // Без скидки
        }
    }

    public double calculateVolumeDiscount(double orderAmount) {
        if (orderAmount > 1000) {
            return 0.10; // Дополнительные 10% за крупный заказ
        } else if (orderAmount > 500) {
            return 0.05; // 5% за средний заказ
        }
        return 0.0;
    }

    public double calculateCustomerTypeDiscount(CustomerType type) {
        switch (type) {
            case VIP:
                return 0.20; // 20% для VIP
            case REGULAR:
                return 0.05; // 5% для постоянных
            case NEW:
                return 0.0; // Без скидки для новых
            default:
                return 0.0;
        }
    }

    public double calculateTotalDiscount(Customer customer, double orderAmount) {
        double loyaltyDiscount = calculateLoyaltyDiscount(customer.getLoyaltyYears());
        double volumeDiscount = calculateVolumeDiscount(orderAmount);
        double typeDiscount = calculateCustomerTypeDiscount(customer.getType());

        // Максимальная скидка не более 30%
        double totalDiscount = loyaltyDiscount + volumeDiscount + typeDiscount;
        return Math.min(totalDiscount, 0.30);
    }
}