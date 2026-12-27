package com.sudarshan;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class FixedWindowLimiterTest {
    
    @Test
    void blocksRequestsAfterLimit() {
        int requests = 3;
        long windowDuration = 2_000;
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDuration);
        assertTrue(fixedWindowLimiter.allow());
        assertTrue(fixedWindowLimiter.allow());
        assertTrue(fixedWindowLimiter.allow());
        assertFalse(fixedWindowLimiter.allow());
    }
    @Test
    void allowRequestsAgainAfterWindow() throws InterruptedException {
        int requests = 3;
        long windowDuration = 10_000;
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDuration);
        assertTrue(fixedWindowLimiter.allow());
        assertTrue(fixedWindowLimiter.allow());
        assertTrue(fixedWindowLimiter.allow());
        assertFalse(fixedWindowLimiter.allow());
        Thread.sleep(10_000);
        assertTrue(fixedWindowLimiter.allow());
    }
}