package com.trafficinspector.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;

import com.trafficinspector.TestDatabaseConfig;

@Tag("Database")
@SpringBootTest
@Import(TestDatabaseConfig.class)
class CustomerRepositoryTest {
    
    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void savedCustomerGetIdAndCreatedTimestamp() {
        CustomerResponse customerResponse = customerRepository.save("AAAAA", "aaaaa@example.com", "fake-hash");
        assertTrue(customerResponse.id() > 0);
        assertEquals("aaaaa@example.com", customerResponse.email());
        assertNotNull(customerResponse.createdAt());
    }

    @Test
    void twoCustomersWithSameEmail() {
        CustomerResponse customerResponse1 = customerRepository.save("BBBBB", "bbbbb@example.com", "fake-hash");
        assertTrue(customerResponse1.id() > 0);
        assertEquals("bbbbb@example.com", customerResponse1.email());
        assertNotNull(customerResponse1.createdAt());
        assertThrows(DuplicateKeyException.class, () -> customerRepository.save("BBBBB", "bbbbb@example.com", "fake-hash"));
    }
}
