package com.trafficinspector.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import com.trafficinspector.TestDatabaseConfig;
import com.trafficinspector.security.SecretTokens;

@Tag("Database")
@Transactional
@SpringBootTest
@Import(TestDatabaseConfig.class)
class LoginServiceTest {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private SecretTokens secretTokens;
    @Autowired
    private LoginService loginService;
    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void rightPasswordGivesToken() {
        customerService.signUp(new CreateCustomerRequest("AAAAA", "aaaaa@example.com","my-secret-1"));
        LoginResponse loginResponse = loginService.login(new LoginRequest("aaaaa@example.com", "my-secret-1"));
        assertNotNull(loginResponse.token());
        assertTrue(loginResponse.expiresAt().isAfter(Instant.now()));
    }

    @Test
    void wrongPasswordIsRefused() {
        customerService.signUp(new CreateCustomerRequest("BBBBB", "bbbbb@example.com","my-secret-1"));
        assertThrows(InvalidCredentialsException.class, () -> loginService.login(new LoginRequest("bbbbb@example.com", "wrong-password")));
    }    

    @Test
    void onlyHashOfTokenIsStored() {
        customerService.signUp(new CreateCustomerRequest("CCCCC", "ccccc@example.com","my-secret-1"));
        LoginResponse loginResponse = loginService.login(new LoginRequest("ccccc@example.com", "my-secret-1"));
        String storedTokenHash = jdbcClient.sql("select token_hash from login_tokens")
                                            .query(String.class)
                                            .single();      
        assertEquals(secretTokens.hash(loginResponse.token()), storedTokenHash);
        assertNotEquals(loginResponse.token(), storedTokenHash);
    }

    @Test
    void capitalsInEmailDoNotMatter() {
        customerService.signUp(new CreateCustomerRequest("DDDDD", "ddddd@example.com","my-secret-1"));
        LoginResponse loginResponse1 = loginService.login(new LoginRequest("ddddd@example.com", "my-secret-1"));
        LoginResponse loginResponse2 = loginService.login(new LoginRequest("DDDDD@example.com", "my-secret-1"));
        assertNotNull(loginResponse1.token());
        assertTrue(loginResponse1.expiresAt().isAfter(Instant.now()));
        assertNotNull(loginResponse2.token());
        assertTrue(loginResponse2.expiresAt().isAfter(Instant.now()));
    }

    @Test
    void unknownEmailIsRefused() {
        assertThrows(InvalidCredentialsException.class, () -> loginService.login(new LoginRequest("eeeee@example.com", "wrong-password")));
    }
}
