package com.example.sales;

import java.util.List;

public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer registerCustomer(String name, String email, int loyaltyYears) {
        CustomerType type = determineCustomerType(loyaltyYears);
        Customer customer = new Customer(null, name, email, loyaltyYears, type);
        return customerRepository.save(customer);
    }

    public Customer updateLoyaltyYears(Long customerId, int newLoyaltyYears) {
        java.util.Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            throw new IllegalArgumentException("Customer not found");
        }

        Customer customer = customerOpt.get();
        customer.setLoyaltyYears(newLoyaltyYears);
        customer.setType(determineCustomerType(newLoyaltyYears));

        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
    }

    private CustomerType determineCustomerType(int loyaltyYears) {
        if (loyaltyYears >= 5) return CustomerType.VIP;
        if (loyaltyYears >= 1) return CustomerType.REGULAR;
        return CustomerType.NEW;
    }
}