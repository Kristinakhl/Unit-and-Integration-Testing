package com.example.sales;

public class SalesStatistics {
    private long totalSalesCount;
    private double totalSalesAmount;
    private double averageCheck;

    public SalesStatistics(long totalSalesCount, double totalSalesAmount, double averageCheck) {
        this.totalSalesCount = totalSalesCount;
        this.totalSalesAmount = totalSalesAmount;
        this.averageCheck = averageCheck;
    }

    public long getTotalSalesCount() {
        return totalSalesCount;
    }

    public double getTotalSalesAmount() {
        return totalSalesAmount;
    }

    public double getAverageCheck() {
        return averageCheck;
    }
}