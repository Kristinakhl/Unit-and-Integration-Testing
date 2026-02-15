package com.example.sales;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        // Инициализация компонентов
        CustomerRepository customerRepository = new InMemoryCustomerRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        DiscountService discountService = new DiscountService();
        CustomerService customerService = new CustomerService(customerRepository);
        OrderService orderService = new OrderService(discountService, orderRepository, customerRepository);

        // Демонстрация работы системы
        System.out.println("=== Система расчета скидок и заказов ===\n");

        // Регистрация клиентов
        Customer vipCustomer = customerService.registerCustomer("Иван Петров", "ivan@test.com", 8);
        Customer newCustomer = customerService.registerCustomer("Мария Сидорова", "maria@test.com", 1);

        System.out.println("Зарегистрированы клиенты:");
        System.out.println("- " + vipCustomer.getName() + " (" + vipCustomer.getType() + ")");
        System.out.println("- " + newCustomer.getName() + " (" + newCustomer.getType() + ")\n");

        // Создание заказов
        OrderResult vipOrder = orderService.createOrder(vipCustomer.getId(), Arrays.asList(
                new OrderItem(1L, "Ноутбук", 1500.0, 1),
                new OrderItem(2L, "Мышь", 50.0, 2)
        ));

        OrderResult newCustomerOrder = orderService.createOrder(newCustomer.getId(), Arrays.asList(
                new OrderItem(3L, "Клавиатура", 100.0, 1)
        ));

        // Вывод результатов
        System.out.println("Результаты заказов:");
        System.out.println("VIP клиент:");
        System.out.println("  - Базовая цена: " + vipOrder.getOrder().getBasePrice() + " руб.");
        System.out.println("  - Скидка: " + (vipOrder.getAppliedDiscount() * 100) + "%");
        System.out.println("  - Финальная цена: " + vipOrder.getOrder().getFinalPrice() + " руб.");

        System.out.println("Новый клиент:");
        System.out.println("  - Базовая цена: " + newCustomerOrder.getOrder().getBasePrice() + " руб.");
        System.out.println("  - Скидка: " + (newCustomerOrder.getAppliedDiscount() * 100) + "%");
        System.out.println("  - Финальная цена: " + newCustomerOrder.getOrder().getFinalPrice() + " руб.");
    }
}