package com.example.sales;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private DiscountService mockDiscountService;

    @Mock
    private OrderRepository mockOrderRepository;

    @Mock
    private CustomerRepository mockCustomerRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(mockDiscountService, mockOrderRepository, mockCustomerRepository);
    }

    @Test
    @DisplayName("Создание заказа для существующего клиента")
    void createOrder_ShouldCreateOrderForExistingCustomer() {
        // Arrange
        Customer customer = new Customer(1L, "John Doe", "john@test.com", 5, CustomerType.VIP);
        List<OrderItem> items = Arrays.asList(
                new OrderItem(1L, "Product 1", 500.0, 2),
                new OrderItem(2L, "Product 2", 300.0, 1)
        );
        Order savedOrder = new Order(1L, customer, items, null);

        when(mockCustomerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(mockDiscountService.calculateTotalDiscount(customer, 1300.0)).thenReturn(0.25);
        when(mockOrderRepository.save(any(Order.class))).thenReturn(savedOrder);

        // Act
        OrderResult result = orderService.createOrder(1L, items);

        // Assert
        assertTrue(result.isSuccess());
        assertNotNull(result.getOrder());
        assertEquals(0.25, result.getAppliedDiscount());
        assertEquals("Order created successfully", result.getMessage());

        verify(mockCustomerRepository).findById(1L);
        verify(mockDiscountService).calculateTotalDiscount(customer, 1300.0);
        verify(mockOrderRepository).save(any(Order.class));
    }

    @Test
    @DisplayName("Создание заказа для несуществующего клиента")
    void createOrder_ShouldFailForNonExistentCustomer() {
        // Arrange
        List<OrderItem> items = Arrays.asList(new OrderItem(1L, "Product", 100.0, 1));
        when(mockCustomerRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        OrderResult result = orderService.createOrder(999L, items);

        // Assert
        assertFalse(result.isSuccess());
        assertNull(result.getOrder());
        assertEquals("Customer not found", result.getMessage());

        verify(mockCustomerRepository).findById(999L);
        verify(mockDiscountService, never()).calculateTotalDiscount(any(), anyDouble());
        verify(mockOrderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Расчет финальной цены заказа")
    void calculateOrderFinalPrice_ShouldApplyDiscount() {
        // Arrange
        Customer customer = new Customer(1L, "Test", "test@test.com", 3, CustomerType.REGULAR);
        List<OrderItem> items = Arrays.asList(new OrderItem(1L, "Product", 1000.0, 1));
        Order order = new Order(1L, customer, items, null);

        when(mockDiscountService.calculateTotalDiscount(customer, 1000.0)).thenReturn(0.15);

        // Act
        double finalPrice = orderService.calculateOrderFinalPrice(order);

        // Assert
        assertEquals(850.0, finalPrice, 0.001); // 1000 - 15% = 850
        assertEquals(0.15, order.getDiscount(), 0.001);
        assertEquals(850.0, order.getFinalPrice(), 0.001);

        verify(mockDiscountService).calculateTotalDiscount(customer, 1000.0);
    }

    @Test
    @DisplayName("Применение кастомной скидки к заказу")
    void applyDiscountToOrder_ShouldApplyCustomDiscount() {
        // Arrange
        Customer customer = new Customer(1L, "Test", "test@test.com", 2, CustomerType.REGULAR);
        List<OrderItem> items = Arrays.asList(new OrderItem(1L, "Product", 500.0, 1));
        Order existingOrder = new Order(1L, customer, items, null);
        Order updatedOrder = new Order(1L, customer, items, null);

        when(mockOrderRepository.findById(1L)).thenReturn(Optional.of(existingOrder));
        when(mockOrderRepository.save(any(Order.class))).thenReturn(updatedOrder);

        // Act
        OrderResult result = orderService.applyDiscountToOrder(1L, 0.20);

        // Assert
        assertTrue(result.isSuccess());
        assertEquals(0.20, result.getAppliedDiscount());
        assertEquals("Discount applied", result.getMessage());

        verify(mockOrderRepository).findById(1L);
        verify(mockOrderRepository).save(any(Order.class));
    }

    @Test
    @DisplayName("Получение заказов клиента")
    void getCustomerOrders_ShouldReturnOrders() {
        // Arrange
        Customer customer = new Customer(1L, "Test", "test@test.com", 2, CustomerType.REGULAR);
        List<Order> orders = Arrays.asList(
                new Order(1L, customer, Arrays.asList(new OrderItem(1L, "Product", 100.0, 1)), null),
                new Order(2L, customer, Arrays.asList(new OrderItem(2L, "Product", 200.0, 2)), null)
        );

        when(mockOrderRepository.findByCustomerId(1L)).thenReturn(orders);

        // Act
        List<Order> result = orderService.getCustomerOrders(1L);

        // Assert
        assertEquals(2, result.size());
        verify(mockOrderRepository).findByCustomerId(1L);
    }
}