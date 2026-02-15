package com.example.sales;

import java.time.LocalDate;
import java.util.List;

public class SalesService {
    private final SalesRepository salesRepository;

    public SalesService(SalesRepository salesRepository) {
        this.salesRepository = salesRepository;
    }

    public long getTotalSalesCount() {
        return salesRepository.findAll().size();
    }

    public double getTotalSalesAmount() {
        List<Sale> sales = salesRepository.findAll();
        return sales.stream()
                .mapToDouble(Sale::getAmount)
                .sum();
    }

    public double getAverageCheck() {
        List<Sale> sales = salesRepository.findAll();
        if (sales.isEmpty()) {
            return 0.0;
        }
        // ИСПРАВЛЕНИЕ: не вызываем getTotalSalesAmount(), чтобы избежать двойного вызова findAll()
        double totalAmount = sales.stream()
                .mapToDouble(Sale::getAmount)
                .sum();
        return totalAmount / sales.size();
    }

    public SalesStatistics getStatisticsForPeriod(LocalDate startDate, LocalDate endDate) {
        List<Sale> sales = salesRepository.findByDateBetween(startDate, endDate);
        long count = sales.size();
        double totalAmount = sales.stream()
                .mapToDouble(Sale::getAmount)
                .sum();
        double average = count > 0 ? totalAmount / count : 0.0;

        return new SalesStatistics(count, totalAmount, average);
    }
}