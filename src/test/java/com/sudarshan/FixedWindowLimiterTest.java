package com.sudarshan;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class FixedWindowLimiterTest {
    
    @Test
    void blocksRequestsAfterLimit() {
        int requests = 3;
        long windowDurationInMillis = 10_000;
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis);
        assertTrue(fixedWindowLimiter.allow());
        assertTrue(fixedWindowLimiter.allow());
        assertTrue(fixedWindowLimiter.allow());
        assertFalse(fixedWindowLimiter.allow());
    }

    @Test
    void allowRequestsAgainAfterWindow() throws InterruptedException {
        int requests = 3;
        long windowDurationInMillis = 2_000;
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis);
        assertTrue(fixedWindowLimiter.allow());
        assertTrue(fixedWindowLimiter.allow());
        assertTrue(fixedWindowLimiter.allow());
        assertFalse(fixedWindowLimiter.allow());
        Thread.sleep(2_500);
        assertTrue(fixedWindowLimiter.allow());
    }

    @Test
    void throwNegativeNumberOfRequests() {
        int requests = -1;
        long windowDurationInMillis = 1_000;
        assertThrows(IllegalArgumentException.class, () -> new FixedWindowLimiter(requests,windowDurationInMillis));
    }

    @Test
    void throwNegativeOrZeroFixedWindowDuration() {
        int requests = 1;
        long windowDurationInMillis = 0;
        assertThrows(IllegalArgumentException.class, () -> new FixedWindowLimiter(requests,windowDurationInMillis));
        long negativeWindowDurationInMillis = -1;
        assertThrows(IllegalArgumentException.class, () -> new FixedWindowLimiter(requests,negativeWindowDurationInMillis));
    }

    @Test
    void blockRequestWithZeroNumberOfRequests() {
        int requests = 0;
        long windowDurationInMillis = 1_000;
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis);
        assertFalse(fixedWindowLimiter.allow());
    }
}
