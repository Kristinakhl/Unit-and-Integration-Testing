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
import static org.mockito.Mockito.*;
//клиенты
//
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository mockCustomerRepository;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService(mockCustomerRepository);
    }

    @Test
    @DisplayName("Регистрация нового клиента")
    void registerCustomer_ShouldSaveCustomerWithCorrectType() {
        // Arrange
        Customer savedCustomer = new Customer(1L, "John Doe", "john@test.com", 0, CustomerType.NEW);
        when(mockCustomerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        // Act
        Customer result = customerService.registerCustomer("John Doe", "john@test.com", 0);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john@test.com", result.getEmail());
        assertEquals(CustomerType.NEW, result.getType());
        verify(mockCustomerRepository).save(any(Customer.class));
    }

    @Test
    @DisplayName("Регистрация VIP клиента")
    void registerCustomer_ShouldSetVIPTypeFor5Years() {
        // Arrange
        Customer savedCustomer = new Customer(1L, "VIP Client", "vip@test.com", 5, CustomerType.VIP);
        when(mockCustomerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        // Act
        Customer result = customerService.registerCustomer("VIP Client", "vip@test.com", 5);

        // Assert
        assertEquals(CustomerType.VIP, result.getType());
        verify(mockCustomerRepository).save(any(Customer.class));
    }

    @Test
    @DisplayName("Обновление лет лояльности клиента")
    void updateLoyaltyYears_ShouldUpdateCustomerType() {
        // Arrange
        Customer existingCustomer = new Customer(1L, "Test", "test@test.com", 2, CustomerType.REGULAR);
        Customer updatedCustomer = new Customer(1L, "Test", "test@test.com", 6, CustomerType.VIP);

        when(mockCustomerRepository.findById(1L)).thenReturn(Optional.of(existingCustomer));
        when(mockCustomerRepository.save(any(Customer.class))).thenReturn(updatedCustomer);

        // Act
        Customer result = customerService.updateLoyaltyYears(1L, 6);

        // Assert
        assertEquals(6, result.getLoyaltyYears());
        assertEquals(CustomerType.VIP, result.getType());
        verify(mockCustomerRepository).findById(1L);
        verify(mockCustomerRepository).save(any(Customer.class));
    }

    @Test
    @DisplayName("Обновление лет лояльности несуществующего клиента")
    void updateLoyaltyYears_ShouldThrowExceptionForNonExistentCustomer() {
        // Arrange
        when(mockCustomerRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            customerService.updateLoyaltyYears(999L, 5);
        });

        verify(mockCustomerRepository).findById(999L);
        verify(mockCustomerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Получение всех клиентов")
    void getAllCustomers_ShouldReturnCustomerList() {
        // Arrange
        List<Customer> customers = Arrays.asList(
                new Customer(1L, "Client 1", "client1@test.com", 2, CustomerType.REGULAR),
                new Customer(2L, "Client 2", "client2@test.com", 7, CustomerType.VIP)
        );
        when(mockCustomerRepository.findAll()).thenReturn(customers);

        // Act
        List<Customer> result = customerService.getAllCustomers();

        // Assert
        assertEquals(2, result.size());
        verify(mockCustomerRepository).findAll();
    }

    @Test
    @DisplayName("Поиск клиента по email")
    void getCustomerByEmail_ShouldReturnCustomer() {
        // Arrange
        Customer customer = new Customer(1L, "Test", "test@test.com", 3, CustomerType.REGULAR);
        when(mockCustomerRepository.findByEmail("test@test.com")).thenReturn(Optional.of(customer));

        // Act
        Customer result = customerService.getCustomerByEmail("test@test.com");

        // Assert
        assertNotNull(result);
        assertEquals("test@test.com", result.getEmail());
        verify(mockCustomerRepository).findByEmail("test@test.com");
    }

    @Test
    @DisplayName("Поиск клиента по несуществующему email")
    void getCustomerByEmail_ShouldThrowExceptionForNonExistentEmail() {
        // Arrange
        when(mockCustomerRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            customerService.getCustomerByEmail("unknown@test.com");
        });
    }
}