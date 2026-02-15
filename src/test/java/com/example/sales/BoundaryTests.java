package com.example.sales;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoundaryTests {

    // проверка на пустой заказ, скидка
    @Test
    @DisplayName("Создание заказа с пустым списком товаров")
    void createOrder_WithEmptyItems_ShouldHaveZeroBasePrice() {
        // Arrange
        CustomerRepository customerRepository = new InMemoryCustomerRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        DiscountService discountService = new DiscountService();
        CustomerService customerService = new CustomerService(customerRepository);
        OrderService orderService = new OrderService(discountService, orderRepository, customerRepository);

        Customer customer = customerService.registerCustomer("Test", "test@test.com", 2);
        List<OrderItem> emptyItems = Collections.emptyList();

        // Act
        OrderResult result = orderService.createOrder(customer.getId(), emptyItems);

        // Assert
        assertTrue(result.isSuccess());
        assertEquals(0.0, result.getOrder().getBasePrice(), 0.001);
        assertEquals(0.0, result.getOrder().getFinalPrice(), 0.001);
    }

    @Test
    @DisplayName("Максимальная скидка не превышает 30%")
    void calculateTotalDiscount_ShouldNotExceed30Percent() {
        // Arrange
        DiscountService discountService = new DiscountService();
        Customer vipCustomer = new Customer(1L, "VIP", "vip@test.com", 15, CustomerType.VIP);

        // Act
        double discount = discountService.calculateTotalDiscount(vipCustomer, 5000.0);

        // Assert
        assertEquals(0.30, discount, 0.001); // Ограничено 30%
    }

    @Test
    @DisplayName("Отрицательные годы лояльности обрабатываются корректно")
    void calculateLoyaltyDiscount_WithNegativeYears_ShouldReturnZero() {
        // Arrange
        DiscountService discountService = new DiscountService();

        // Act
        double discount = discountService.calculateLoyaltyDiscount(-5);

        // Assert
        assertEquals(0.0, discount, 0.001);
    }

    @Test
    @DisplayName("Отрицательная цена заказа обрабатывается корректно")
    void calculateVolumeDiscount_WithNegativeAmount_ShouldReturnZero() {
        // Arrange
        DiscountService discountService = new DiscountService();

        // Act
        double discount = discountService.calculateVolumeDiscount(-100.0);

        // Assert
        assertEquals(0.0, discount, 0.001);
    }
}