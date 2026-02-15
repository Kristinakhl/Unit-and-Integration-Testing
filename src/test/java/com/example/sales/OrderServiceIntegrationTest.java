package com.example.sales;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
// проверяют работу OrderService вместе с CustomerService, DiscountService и репозиториями
class OrderServiceIntegrationTest {

    private CustomerRepository customerRepository;
    private OrderRepository orderRepository;
    private DiscountService discountService;
    private CustomerService customerService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        customerRepository = new InMemoryCustomerRepository();
        orderRepository = new InMemoryOrderRepository();
        discountService = new DiscountService();
        customerService = new CustomerService(customerRepository);
        orderService = new OrderService(discountService, orderRepository, customerRepository);
    }

    @Test
    @DisplayName("Интеграционный тест: полный цикл создания заказа")
    void integrationTest_FullOrderCreationCycle() {
        // Arrange
        Customer customer = customerService.registerCustomer("Integration Test", "integration@test.com", 6);

        List<OrderItem> items = Arrays.asList(
                new OrderItem(1L, "Laptop", 1500.0, 1),
                new OrderItem(2L, "Mouse", 50.0, 2)
        );

        // Act
        OrderResult result = orderService.createOrder(customer.getId(), items);

        // Assert
        assertTrue(result.isSuccess());
        assertNotNull(result.getOrder());
        assertEquals(1600.0, result.getOrder().getBasePrice(), 0.001); // 1500 + 50*2
        assertEquals(OrderStatus.CONFIRMED, result.getOrder().getStatus());

        // VIP (20%) + Volume (10%) + Loyalty (10%) = 40%, но ограничено 30%
        assertEquals(0.30, result.getAppliedDiscount(), 0.001);
        assertEquals(1120.0, result.getOrder().getFinalPrice(), 0.001); // 1600 - 30% = 1120
    }

    @Test
    @DisplayName("Интеграционный тест: заказ для нового клиента")
    void integrationTest_OrderForNewCustomer() {
        // Arrange
        Customer newCustomer = customerService.registerCustomer("New Customer", "new@test.com", 0);

        List<OrderItem> items = Arrays.asList(
                new OrderItem(1L, "Product", 300.0, 1)
        );

        // Act
        OrderResult result = orderService.createOrder(newCustomer.getId(), items);

        // Assert
        assertTrue(result.isSuccess());
        assertEquals(0.0, result.getAppliedDiscount(), 0.001); // Без скидки
        assertEquals(300.0, result.getOrder().getFinalPrice(), 0.001);
        assertEquals(CustomerType.NEW, newCustomer.getType());
    }

    @Test
    @DisplayName("Интеграционный тест: обновление лояльности и перерасчет заказов")
    void integrationTest_UpdateLoyaltyAndRecalculate() {
        // Arrange
        Customer customer = customerService.registerCustomer("Loyalty Test", "loyalty@test.com", 2);

        List<OrderItem> items = Arrays.asList(new OrderItem(1L, "Product", 1000.0, 1));
        OrderResult orderResult = orderService.createOrder(customer.getId(), items);

        double initialDiscount = orderResult.getAppliedDiscount();

        // Act - повышаем лояльность
        Customer updatedCustomer = customerService.updateLoyaltyYears(customer.getId(), 5);

        // Пересчитываем заказ
        double newFinalPrice = orderService.calculateOrderFinalPrice(orderResult.getOrder());

        // Assert
        assertEquals(CustomerType.VIP, updatedCustomer.getType());
        assertTrue(initialDiscount < 0.20); // Изначальная скидка меньше
        assertEquals(800.0, newFinalPrice, 0.001); // 1000 - 20% = 800
    }

    @Test
    @DisplayName("Интеграционный тест: получение заказов клиента")
    void integrationTest_GetCustomerOrders() {
        // Arrange
        Customer customer = customerService.registerCustomer("Multi Order", "multi@test.com", 3);

        List<OrderItem> items1 = Arrays.asList(new OrderItem(1L, "Product A", 100.0, 1));
        List<OrderItem> items2 = Arrays.asList(new OrderItem(2L, "Product B", 200.0, 1));

        orderService.createOrder(customer.getId(), items1);
        orderService.createOrder(customer.getId(), items2);

        // Act
        List<Order> orders = orderService.getCustomerOrders(customer.getId());

        // Assert
        assertEquals(2, orders.size());
        assertEquals(100.0, orders.get(0).getBasePrice(), 0.001);
        assertEquals(200.0, orders.get(1).getBasePrice(), 0.001);
    }

    @Test
    @DisplayName("Интеграционный тест: применение кастомной скидки")
    void integrationTest_ApplyCustomDiscount() {
        // Arrange
        Customer customer = customerService.registerCustomer("Custom Discount", "custom@test.com", 1);
        List<OrderItem> items = Arrays.asList(new OrderItem(1L, "Product", 500.0, 1));
        OrderResult orderResult = orderService.createOrder(customer.getId(), items);

        // Act
        OrderResult discountResult = orderService.applyDiscountToOrder(
                orderResult.getOrder().getId(), 0.25
        );

        // Assert
        assertTrue(discountResult.isSuccess());
        assertEquals(0.25, discountResult.getAppliedDiscount());
        assertEquals(375.0, discountResult.getOrder().getFinalPrice(), 0.001); // 500 - 25% = 375
    }
}