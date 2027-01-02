package com.trafficinspector.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class SecretTokensTest {
    private final SecretTokens secretTokens = new SecretTokens();
    
    @Test
    void twoGeneratedTokensAreDifferent() {
        String token1 = secretTokens.generate();
        String token2 = secretTokens.generate();
        assertNotEquals(token1, token2);
    }

    @Test
    void sameTokenGivesSameHash() {
        String token = secretTokens.generate();
        String hash1 = secretTokens.hash(token);
        String hash2 = secretTokens.hash(token);
        assertEquals(hash1, hash2);
    }

    @Test
    void hashIsNotTheToken() {
        String token = secretTokens.generate();
        String hash = secretTokens.hash(token);
        assertNotEquals(token, hash);
    }
}
