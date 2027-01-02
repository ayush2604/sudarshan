package com.trafficinspector.customer;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.trafficinspector.TestDatabaseConfig;

@Tag("Database")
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
        String password = "my-secret-1";
        @SuppressWarnings("unused")
        CustomerResponse customerResponse = customerService.signUp(new CreateCustomerRequest("CCCCC", "ccccc@example.com", password));
        String storedHash = jdbcClient.sql("select password_hash from customers where email = :email")
                                    .param("email","ccccc@example.com")
                                    .query(String.class)
                                    .single();
        assertNotEquals(password, storedHash);
    }

    @Test
    void hashedPasswordMatches() {
        String password = "my-secret-1";
        @SuppressWarnings("unused")
        CustomerResponse customerResponse = customerService.signUp(new CreateCustomerRequest("DDDDD", "ddddd@example.com", password));
        String storedHash = jdbcClient.sql("select password_hash from customers where email = :email")
                                    .param("email","ddddd@example.com")
                                    .query(String.class)
                                    .single();
        assertTrue(passwordEncoder.matches(password, storedHash));
    }
}
