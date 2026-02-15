package com.example.sales;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Optional<Order> findById(Long id);
    List<Order> findAll();
    Order save(Order order);
    void delete(Long id);
    List<Order> findByCustomerId(Long customerId);
}