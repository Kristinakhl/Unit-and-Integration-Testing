package com.example.sales;

import java.time.LocalDateTime;
import java.util.List;

public class OrderService {
    private final DiscountService discountService;
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public OrderService(DiscountService discountService,
                        OrderRepository orderRepository,
                        CustomerRepository customerRepository) {
        this.discountService = discountService;
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    public OrderResult createOrder(Long customerId, List<OrderItem> items) {
        // Находим клиента
        java.util.Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            return new OrderResult(false, null, "Customer not found", 0.0);
        }

        Customer customer = customerOpt.get();

        // Создаем заказ
        Order order = new Order(null, customer, items, LocalDateTime.now());

        // Рассчитываем скидку
        double discount = discountService.calculateTotalDiscount(customer, order.getBasePrice());
        double discountAmount = order.getBasePrice() * discount;
        double finalPrice = order.getBasePrice() - discountAmount;

        // Устанавливаем цены
        order.setDiscount(discount);
        order.setFinalPrice(finalPrice);
        order.setStatus(OrderStatus.CONFIRMED);

        // Сохраняем заказ
        Order savedOrder = orderRepository.save(order);

        return new OrderResult(true, savedOrder, "Order created successfully", discount);
    }

    public double calculateOrderFinalPrice(Order order) {
        Customer customer = order.getCustomer();
        double discount = discountService.calculateTotalDiscount(customer, order.getBasePrice());
        double finalPrice = order.getBasePrice() * (1 - discount);

        order.setDiscount(discount);
        order.setFinalPrice(finalPrice);

        return finalPrice;
    }

    public List<Order> getCustomerOrders(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    public OrderResult applyDiscountToOrder(Long orderId, double customDiscount) {
        java.util.Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return new OrderResult(false, null, "Order not found", 0.0);
        }

        Order order = orderOpt.get();
        double finalPrice = order.getBasePrice() * (1 - customDiscount);
        order.setDiscount(customDiscount);
        order.setFinalPrice(finalPrice);

        Order updatedOrder = orderRepository.save(order);
        return new OrderResult(true, updatedOrder, "Discount applied", customDiscount);
    }
}