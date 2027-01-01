package com.trafficinspector.customer;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordHashTest {
    
    @Test
    void hashSamePasswordTwice() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String first = encoder.encode("my-secret-1");
        String second = encoder.encode("my-secret-1");
        assertNotEquals(first,second);
    }

    @Test
    void samePasswordGetsDifferentHashesThatBothMatch() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String first = encoder.encode("my-secret-1");
        String second = encoder.encode("my-secret-2");
        assertNotEquals(first,second);
        assertTrue(encoder.matches("my-secret-1", first));
        assertTrue(encoder.matches("my-secret-2", second));
        assertFalse(encoder.matches("wrong-password", first));
        assertFalse(encoder.matches("wrong-password", second));
    }
}
