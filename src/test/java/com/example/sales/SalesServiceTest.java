package com.example.sales;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalesServiceTest {

    @Mock
    private SalesRepository mockSalesRepository;

    private SalesService salesService;

    @BeforeEach
    void setUp() {
        salesService = new SalesService(mockSalesRepository);
    }

    @Test
    @DisplayName("Подсчет общего количества продаж - успешный случай")
    void getTotalSalesCount_ShouldReturnCorrectCount() {
        List<Sale> mockSales = Arrays.asList(
                new Sale(1L, 100.0, LocalDate.now()),
                new Sale(2L, 200.0, LocalDate.now()),
                new Sale(3L, 300.0, LocalDate.now())
        );
        when(mockSalesRepository.findAll()).thenReturn(mockSales);

        long result = salesService.getTotalSalesCount();

        assertEquals(3, result);
        verify(mockSalesRepository).findAll();
    }

    @Test
    @DisplayName("Расчет общей суммы продаж - успешный случай")
    void getTotalSalesAmount_ShouldReturnCorrectSum() {
        List<Sale> mockSales = Arrays.asList(
                new Sale(1L, 100.0, LocalDate.now()),
                new Sale(2L, 200.0, LocalDate.now()),
                new Sale(3L, 300.0, LocalDate.now())
        );
        when(mockSalesRepository.findAll()).thenReturn(mockSales);

        double result = salesService.getTotalSalesAmount();

        assertEquals(600.0, result, 0.001);
        verify(mockSalesRepository).findAll();
    }

    @Test
    @DisplayName("Вычисление среднего чека - успешный случай")
    void getAverageCheck_ShouldReturnCorrectAverage() {
        List<Sale> mockSales = Arrays.asList(
                new Sale(1L, 100.0, LocalDate.now()),
                new Sale(2L, 200.0, LocalDate.now()),
                new Sale(3L, 300.0, LocalDate.now())
        );
        when(mockSalesRepository.findAll()).thenReturn(mockSales);

        double result = salesService.getAverageCheck();

        assertEquals(200.0, result, 0.001);

        // ИСПРАВЛЕНИЕ: если используете первую версию кода (без вызова getTotalSalesAmount())
        verify(mockSalesRepository, times(1)).findAll();

        // ИЛИ если используете вторую версию кода (с вызовом getTotalSalesAmount())
        // verify(mockSalesRepository, times(2)).findAll();
    }

    @Test
    @DisplayName("Вычисление среднего чека при отсутствии продаж")
    void getAverageCheck_ShouldReturnZeroWhenNoSales() {
        when(mockSalesRepository.findAll()).thenReturn(Arrays.asList());

        double result = salesService.getAverageCheck();

        assertEquals(0.0, result, 0.001);
        verify(mockSalesRepository).findAll();
    }

    @Test
    @DisplayName("Статистика за период - успешный случай")
    void getStatisticsForPeriod_ShouldReturnCorrectStatistics() {
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 1, 31);
        List<Sale> mockSales = Arrays.asList(
                new Sale(1L, 100.0, LocalDate.of(2024, 1, 10)),
                new Sale(2L, 200.0, LocalDate.of(2024, 1, 15))
        );
        when(mockSalesRepository.findByDateBetween(startDate, endDate)).thenReturn(mockSales);

        SalesStatistics statistics = salesService.getStatisticsForPeriod(startDate, endDate);

        assertEquals(2, statistics.getTotalSalesCount());
        assertEquals(300.0, statistics.getTotalSalesAmount(), 0.001);
        assertEquals(150.0, statistics.getAverageCheck(), 0.001);
        verify(mockSalesRepository).findByDateBetween(startDate, endDate);
    }
}