package com.sudarshan;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TokenBucketLimiterTest {

    @Test
    void blocksRequestsAfterLimit() {
        double maxTokens = 3;
        double refillRatePerMillis = 0.001;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        assertTrue(tokenBucketLimiter.allow());
        assertTrue(tokenBucketLimiter.allow());
        assertTrue(tokenBucketLimiter.allow());
        assertFalse(tokenBucketLimiter.allow());
    }

    @Test
    void checkFractionalTokenUpdate() {
        double maxTokens = 3;
        double refillRatePerMillis = 0.001;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        assertTrue(tokenBucketLimiter.allow());
        assertTrue(tokenBucketLimiter.allow());
        assertTrue(tokenBucketLimiter.allow());
        assertFalse(tokenBucketLimiter.allow());
        timeSource.advance(999);
        assertFalse(tokenBucketLimiter.allow());
        timeSource.advance(1);
        assertTrue(tokenBucketLimiter.allow());
    }

    @Test
    void checkMaxTokensCap() {
        double maxTokens = 3;
        double refillRatePerMillis = 0.001;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        assertTrue(tokenBucketLimiter.allow());
        assertTrue(tokenBucketLimiter.allow());
        assertTrue(tokenBucketLimiter.allow());
        assertFalse(tokenBucketLimiter.allow());
        timeSource.advance(3_600_000);
        assertTrue(tokenBucketLimiter.allow());
        assertTrue(tokenBucketLimiter.allow());
        assertTrue(tokenBucketLimiter.allow());
        assertFalse(tokenBucketLimiter.allow());
    }

    @Test
    void throwNegativeNumberOfMaxTokens() {
        double maxTokens = -1;
        double refillRatePerMillis = 1_000;
        FakeTimeSource timeSource = new FakeTimeSource();
        assertThrows(IllegalArgumentException.class, () -> new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource));
    }

    @Test
    void throwNegativeOrZeroRefillRate() {
        double maxTokens = 3;
        double refillRatePerMillis = 0;
        FakeTimeSource timeSource = new FakeTimeSource();
        assertThrows(IllegalArgumentException.class, () -> new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource));
        double negativeRefillRatePerMillis = -1;
        assertThrows(IllegalArgumentException.class, () -> new TokenBucketLimiter(maxTokens,negativeRefillRatePerMillis,timeSource));
    }

    @Test
    void blockRequestWithZeroNumberOfRequests() {
        double maxTokens = 0;
        double refillRatePerMillis = 0.001;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        assertFalse(tokenBucketLimiter.allow());
        timeSource.advance(1_000);
        assertFalse(tokenBucketLimiter.allow());
    }

    @Test
    void blockTwiceTheLimitAroundRefillDuration() {
        double maxTokens = 3;
        double refillRatePerMillis = 0.0003;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        timeSource.advance(9_900);
        assertTrue(tokenBucketLimiter.allow());
        assertTrue(tokenBucketLimiter.allow());
        assertTrue(tokenBucketLimiter.allow());
        timeSource.advance(100);
        assertFalse(tokenBucketLimiter.allow());
        assertFalse(tokenBucketLimiter.allow());
        assertFalse(tokenBucketLimiter.allow());
    }

    @Test
    void blockRequestsTillThereIsAToken() {
        double maxTokens = 1;
        double refillRatePerMillis = 0.001;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        assertTrue(tokenBucketLimiter.allow());
        for(int request=0;request<9;request++) {
            timeSource.advance(100);
            assertFalse(tokenBucketLimiter.allow());
        }
        // Advancing the clock by extra 1 ms to avoid precision error while using double data type
        timeSource.advance(101);
        assertTrue(tokenBucketLimiter.allow());
    }
}
