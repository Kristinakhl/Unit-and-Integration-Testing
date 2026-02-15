package com.example.sales;

public class Customer {
    private Long id;
    private String name;
    private String email;
    private int loyaltyYears;
    private CustomerType type; // VIP, REGULAR, NEW

    public Customer() {}

    public Customer(Long id, String name, String email, int loyaltyYears, CustomerType type) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.loyaltyYears = loyaltyYears;
        this.type = type;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getLoyaltyYears() { return loyaltyYears; }
    public void setLoyaltyYears(int loyaltyYears) { this.loyaltyYears = loyaltyYears; }
    public CustomerType getType() { return type; }
    public void setType(CustomerType type) { this.type = type; }
}