package com.trafficinspector.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.trafficinspector.TestDatabaseConfig;

@SpringBootTest
@Import(TestDatabaseConfig.class)
public class CustomerRepositoryTest {
    
    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void savedCustomerGetIdAndCreatedTimestamp() {
        CustomerResponse customerResponse = customerRepository.save("AAAAA", "aaaaa@example.com", "fake-hash");
        assertTrue(customerResponse.id() > 0);
        assertEquals("aaaaa@example.com", customerResponse.email());
        assertNotNull(customerResponse.createdAt());
    }
}
