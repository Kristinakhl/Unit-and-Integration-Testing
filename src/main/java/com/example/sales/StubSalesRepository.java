package com.example.sales;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StubSalesRepository implements SalesRepository {
    private List<Sale> sales = new ArrayList<>();

    public StubSalesRepository() {
        sales.add(new Sale(1L, 100.0, LocalDate.of(2024, 1, 10)));
        sales.add(new Sale(2L, 200.0, LocalDate.of(2024, 1, 15)));
        sales.add(new Sale(3L, 300.0, LocalDate.of(2024, 2, 1)));
        sales.add(new Sale(4L, 150.0, LocalDate.of(2024, 2, 10)));
        sales.add(new Sale(5L, 250.0, LocalDate.of(2024, 3, 5)));
    }

    @Override
    public List<Sale> findAll() {
        return new ArrayList<>(sales);
    }

    @Override
    public List<Sale> findByDateBetween(LocalDate startDate, LocalDate endDate) {
        return sales.stream()
                .filter(sale -> !sale.getDate().isBefore(startDate) && !sale.getDate().isAfter(endDate))
                .collect(Collectors.toList());
    }

    @Override
    public List<Sale> findByAmountGreaterThan(Double minAmount) {
        return sales.stream()
                .filter(sale -> sale.getAmount() > minAmount)
                .collect(Collectors.toList());
    }
}