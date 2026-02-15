package com.example.sales;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    Optional<Customer> findById(Long id);
    List<Customer> findAll();
    Customer save(Customer customer);
    void delete(Long id);
    Optional<Customer> findByEmail(String email);
}