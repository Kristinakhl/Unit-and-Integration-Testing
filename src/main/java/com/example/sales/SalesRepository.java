package com.example.sales;

import java.time.LocalDate;
import java.util.List;

public interface SalesRepository {
    List<Sale> findAll();
    List<Sale> findByDateBetween(LocalDate startDate, LocalDate endDate);
    List<Sale> findByAmountGreaterThan(Double minAmount);
}