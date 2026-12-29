package com.trafficinspector.limiter;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;

import java.util.concurrent.atomic.AtomicInteger;

class TokenBucketLimiterTest {

    @Test
    void blocksRequestsAfterLimit() {
        double maxTokens = 3;
        double refillRatePerMillis = 0.001;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertFalse(tokenBucketLimiter.allow().allowed());
    }

    @Test
    void checkFractionalTokenUpdate() {
        double maxTokens = 3;
        double refillRatePerMillis = 0.001;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertFalse(tokenBucketLimiter.allow().allowed());
        timeSource.advance(999);
        assertFalse(tokenBucketLimiter.allow().allowed());
        timeSource.advance(1);
        assertTrue(tokenBucketLimiter.allow().allowed());
    }

    @Test
    void checkMaxTokensCap() {
        double maxTokens = 3;
        double refillRatePerMillis = 0.001;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertFalse(tokenBucketLimiter.allow().allowed());
        timeSource.advance(3_600_000);
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertFalse(tokenBucketLimiter.allow().allowed());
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
        assertFalse(tokenBucketLimiter.allow().allowed());
        timeSource.advance(1_000);
        assertFalse(tokenBucketLimiter.allow().allowed());
    }

    @Test
    void blockTwiceTheLimitAroundRefillDuration() {
        double maxTokens = 3;
        double refillRatePerMillis = 0.0003;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        timeSource.advance(9_900);
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertTrue(tokenBucketLimiter.allow().allowed());
        assertTrue(tokenBucketLimiter.allow().allowed());
        timeSource.advance(100);
        assertFalse(tokenBucketLimiter.allow().allowed());
        assertFalse(tokenBucketLimiter.allow().allowed());
        assertFalse(tokenBucketLimiter.allow().allowed());
    }

    @Test
    void blockRequestsTillThereIsAToken() {
        double maxTokens = 1;
        double refillRatePerMillis = 0.001;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        assertTrue(tokenBucketLimiter.allow().allowed());
        for(int request=0;request<9;request++) {
            timeSource.advance(100);
            assertFalse(tokenBucketLimiter.allow().allowed());
        }
        // Advancing the clock by extra 1 ms to avoid precision error while using double data type
        timeSource.advance(101);
        assertTrue(tokenBucketLimiter.allow().allowed());
    }

    @Test
    void multipleThreadsCannotExceedLimit() throws InterruptedException {
        long maxTokens = 1000;
        double refillRatePerMillis = 0.01;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        int numberOfThreads = 10;
        int totalNumberOfCallsPerThread = 1000;
        AtomicInteger totalCallsAllowed = new AtomicInteger(0);
        List<Thread> callingThreads = new ArrayList<>();
        for(int numThread = 0; numThread < numberOfThreads; numThread++) {
            Thread worker = new Thread(() -> {
                for(int numCall = 0; numCall < totalNumberOfCallsPerThread; numCall++) {
                    if(tokenBucketLimiter.allow().allowed()) {
                        totalCallsAllowed.incrementAndGet();
                    }
                }
            });
            callingThreads.add(worker);
            worker.start();
        }
        for(int numThread = 0; numThread < numberOfThreads; numThread++) {
            callingThreads.get(numThread).join();
        }
        assertEquals(maxTokens,totalCallsAllowed.get());
    }

    @Test
    void waitForNextToken() {
        long maxTokens = 2;
        double refillRatePerMillis = 0.001;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        LimitDecision expectedLimitDecision1 = new LimitDecision(true,1,0);
        LimitDecision actualLimitDecision1 = tokenBucketLimiter.allow();
        assertEquals(expectedLimitDecision1, actualLimitDecision1);
        LimitDecision expectedLimitDecision2 = new LimitDecision(true,0,0);
        LimitDecision actualLimitDecision2 = tokenBucketLimiter.allow();
        assertEquals(expectedLimitDecision2, actualLimitDecision2);
        timeSource.advance(400);
        LimitDecision expectedLimitDecision3 = new LimitDecision(false,0,600);
        LimitDecision actualLimitDecision3 = tokenBucketLimiter.allow();
        assertEquals(expectedLimitDecision3, actualLimitDecision3);
    }

    @Test
    void waitDurationRoundsUp() {
        long maxTokens = 1;
        double refillRatePerMillis = 0.003;
        FakeTimeSource timeSource = new FakeTimeSource();
        TokenBucketLimiter tokenBucketLimiter = new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource);
        LimitDecision expectedLimitDecision1 = new LimitDecision(true,0,0);
        LimitDecision actualLimitDecision1 = tokenBucketLimiter.allow();
        assertEquals(expectedLimitDecision1, actualLimitDecision1);
        LimitDecision expectedLimitDecision2 = new LimitDecision(false,0,334);
        LimitDecision actualLimitDecision2 = tokenBucketLimiter.allow();
        assertEquals(expectedLimitDecision2, actualLimitDecision2);
    }
}
