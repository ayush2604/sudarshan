package com.trafficinspector.customer;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.trafficinspector.TestDatabaseConfig;

@SpringBootTest
@Import(TestDatabaseConfig.class)
class CustomerServiceTest {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private JdbcClient jdbcClient;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void passwordIsNotStoredInDatabase() {
        CustomerResponse customerResponse = customerService.signUp(new CreateCustomerRequest("CCCCC", "ccccc@example.com", "fake-hash"));
        String storedHash = jdbcClient.sql("select password_hash from customers where email = :email")
                                    .param("email","ccccc@example.com")
                                    .query(String.class)
                                    .single();
        assertNotEquals("fake-hash", storedHash);
    }

    @Test
    void hashedPasswordMatches() {
        String storedHash = jdbcClient.sql("select password_hash from customers where email = :email")
                                    .param("email","ccccc@example.com")
                                    .query(String.class)
                                    .single();
        assertTrue(passwordEncoder.matches("fake-hash", storedHash));
    }
}
