package com.trafficinspector.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import com.trafficinspector.TestDatabaseConfig;

@Tag("Database")
@Transactional
@SpringBootTest
@Import(TestDatabaseConfig.class)
class LoginTokenRepositoryTest {
    
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private JdbcClient jdbcClient;
    @Autowired
    private LoginTokenRepository loginTokenRepository;

    @Test
    void tokenIsSavedForItsCustomer() {
        String passwordHash = "fake-hash";
        String tokenHash = "fake-token-hash";
        CustomerResponse customerResponse = customerRepository.save("AAAAA", "aaaaa@example.com", passwordHash);
        assertTrue(customerResponse.id() > 0);
        loginTokenRepository.save(customerResponse.id(), tokenHash, Instant.now().plus(Duration.ofHours(24)));
        Long customerId = jdbcClient.sql("select customer_id from login_tokens where token_hash = :token_hash")
                                    .param("token_hash",tokenHash)
                                    .query(Long.class)
                                    .single();
        assertEquals(customerResponse.id(), customerId);
    }
}