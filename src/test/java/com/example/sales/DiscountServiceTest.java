package com.example.sales;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;
//расчёт скидок
class DiscountServiceTest {

    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        discountService = new DiscountService();
    }

    @Test
    @DisplayName("Расчет скидки за лояльность для клиента с 5 лет стажа - граничное значение")
    void calculateLoyaltyDiscount_ShouldReturn10PercentFor5Years() {
        double discount = discountService.calculateLoyaltyDiscount(5);
        assertEquals(0.10, discount, 0.001);
    }

    @Test
    @DisplayName("Расчет скидки за лояльность для клиента с 6 лет стажа")
    void calculateLoyaltyDiscount_ShouldReturn10PercentFor6Years() {
        double discount = discountService.calculateLoyaltyDiscount(6);
        assertEquals(0.10, discount, 0.001);
    }

    @ParameterizedTest
    @DisplayName("Параметризованный тест скидок за лояльность")
    @CsvSource({
            "0, 0.0",
            "1, 0.0",
            "2, 0.05",
            "4, 0.05",
            "5, 0.10",
            "7, 0.10",
            "10, 0.15",
            "15, 0.15"
    })
    void calculateLoyaltyDiscount_ParameterizedTest(int years, double expectedDiscount) {
        double discount = discountService.calculateLoyaltyDiscount(years);
        assertEquals(expectedDiscount, discount, 0.001);
    }

    @Test
    @DisplayName("Расчет скидки за объем для заказа на 1000+")
    void calculateVolumeDiscount_ShouldReturn10PercentForLargeOrder() {
        double discount = discountService.calculateVolumeDiscount(1500.0);
        assertEquals(0.10, discount, 0.001);
    }

    @Test
    @DisplayName("Расчет скидки за объем для заказа на 500-1000")
    void calculateVolumeDiscount_ShouldReturn5PercentForMediumOrder() {
        double discount = discountService.calculateVolumeDiscount(750.0);
        assertEquals(0.05, discount, 0.001);
    }

    @Test
    @DisplayName("Расчет скидки за объем для маленького заказа")
    void calculateVolumeDiscount_ShouldReturnZeroForSmallOrder() {
        double discount = discountService.calculateVolumeDiscount(300.0);
        assertEquals(0.0, discount, 0.001);
    }

    @Test
    @DisplayName("Расчет скидки по типу клиента для VIP")
    void calculateCustomerTypeDiscount_ShouldReturn20PercentForVIP() {
        double discount = discountService.calculateCustomerTypeDiscount(CustomerType.VIP);
        assertEquals(0.20, discount, 0.001);
    }

    @Test
    @DisplayName("Расчет скидки по типу клиента для REGULAR")
    void calculateCustomerTypeDiscount_ShouldReturn5PercentForRegular() {
        double discount = discountService.calculateCustomerTypeDiscount(CustomerType.REGULAR);
        assertEquals(0.05, discount, 0.001);
    }

    @Test
    @DisplayName("Расчет скидки по типу клиента для NEW")
    void calculateCustomerTypeDiscount_ShouldReturnZeroForNew() {
        double discount = discountService.calculateCustomerTypeDiscount(CustomerType.NEW);
        assertEquals(0.0, discount, 0.001);
    }

    @Test
    @DisplayName("Расчет общей скидки для VIP клиента с большим заказом")
    void calculateTotalDiscount_ShouldCombineDiscountsForVIP() {
        Customer vipCustomer = new Customer(1L, "VIP Client", "vip@test.com", 8, CustomerType.VIP);
        double totalDiscount = discountService.calculateTotalDiscount(vipCustomer, 2000.0);

        // VIP (20%) + Volume (10%) + Loyalty (10%) = 40%, но ограничено 30%
        assertEquals(0.30, totalDiscount, 0.001);
    }

    @Test
    @DisplayName("Расчет общей скидки для нового клиента с маленьким заказом")
    void calculateTotalDiscount_ShouldReturnZeroForNewCustomer() {
        Customer newCustomer = new Customer(2L, "New Client", "new@test.com", 0, CustomerType.NEW);
        double totalDiscount = discountService.calculateTotalDiscount(newCustomer, 100.0);

        assertEquals(0.0, totalDiscount, 0.001);
    }

    @Test
    @DisplayName("Расчет общей скидки для постоянного клиента")
    void calculateTotalDiscount_ShouldCombineDiscountsForRegular() {
        Customer regularCustomer = new Customer(3L, "Regular Client", "regular@test.com", 3, CustomerType.REGULAR);
        double totalDiscount = discountService.calculateTotalDiscount(regularCustomer, 600.0);

        // Regular (5%) + Volume (5%) + Loyalty (5%) = 15%
        assertEquals(0.15, totalDiscount, 0.001);
    }
}