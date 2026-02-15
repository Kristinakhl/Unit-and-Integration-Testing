package com.example.sales;

public class OrderResult {
    private boolean success;
    private Order order;
    private String message;
    private double appliedDiscount;

    public OrderResult(boolean success, Order order, String message, double appliedDiscount) {
        this.success = success;
        this.order = order;
        this.message = message;
        this.appliedDiscount = appliedDiscount;
    }

    // Геттеры
    public boolean isSuccess() { return success; }
    public Order getOrder() { return order; }
    public String getMessage() { return message; }
    public double getAppliedDiscount() { return appliedDiscount; }
}