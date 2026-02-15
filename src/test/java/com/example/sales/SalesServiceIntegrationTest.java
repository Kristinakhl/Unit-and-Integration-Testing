package com.example.sales;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SalesServiceIntegrationTest {

    @Test
    @DisplayName("Интеграционный тест: полная статистика")
    void integrationTest_CompleteStatistics() {
        SalesRepository stubSalesRepository = new StubSalesRepository();
        SalesService salesService = new SalesService(stubSalesRepository);

        long totalSalesCount = salesService.getTotalSalesCount();
        double totalSalesAmount = salesService.getTotalSalesAmount();
        double averageCheck = salesService.getAverageCheck();

        assertEquals(5, totalSalesCount);
        assertEquals(1000.0, totalSalesAmount, 0.001);
        assertEquals(200.0, averageCheck, 0.001);
    }

    @Test
    @DisplayName("Интеграционный тест: пустая база данных")
    void integrationTest_EmptyDatabase() {
        SalesRepository emptyRepository = new StubSalesRepository() {
            @Override
            public java.util.List<Sale> findAll() {
                return Collections.emptyList();
            }
        };
        SalesService salesService = new SalesService(emptyRepository);

        long totalSalesCount = salesService.getTotalSalesCount();
        double totalSalesAmount = salesService.getTotalSalesAmount();
        double averageCheck = salesService.getAverageCheck();

        assertEquals(0, totalSalesCount);
        assertEquals(0.0, totalSalesAmount, 0.001);
        assertEquals(0.0, averageCheck, 0.001);
    }

    @Test
    @DisplayName("Интеграционный тест: фильтрация по дате")
    void integrationTest_DateFiltering() {
        SalesRepository stubSalesRepository = new StubSalesRepository();
        SalesService salesService = new SalesService(stubSalesRepository);
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 1, 31);

        SalesStatistics statistics = salesService.getStatisticsForPeriod(startDate, endDate);

        assertEquals(2, statistics.getTotalSalesCount());
        assertEquals(300.0, statistics.getTotalSalesAmount(), 0.001);
        assertEquals(150.0, statistics.getAverageCheck(), 0.001);
    }
}