package com.trafficinspector.limiter;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;

import java.util.concurrent.atomic.AtomicInteger;

class FixedWindowLimiterTest {
    
    @Test
    void blocksRequestsAfterLimit() {
        int requests = 3;
        long windowDurationInMillis = 10_000;
        FakeTimeSource timeSource = new FakeTimeSource();
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis,timeSource);
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertFalse(fixedWindowLimiter.allow().allowed());
    }

    @Test
    void allowRequestsAgainAfterWindow() {
        int requests = 3;
        long windowDurationInMillis = 2_000;
        FakeTimeSource timeSource = new FakeTimeSource();
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis,timeSource);
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertFalse(fixedWindowLimiter.allow().allowed());
        timeSource.advance(2_500);
        assertTrue(fixedWindowLimiter.allow().allowed());
    }

    @Test
    void blockRequestsAfterLimitAndAllowAfterReset() {
        int requests = 3;
        long windowDurationInMillis = 10_000;
        FakeTimeSource timeSource = new FakeTimeSource();
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis,timeSource);
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertFalse(fixedWindowLimiter.allow().allowed());
        timeSource.advance(9_999);
        assertFalse(fixedWindowLimiter.allow().allowed());
        timeSource.advance(1);
        assertTrue(fixedWindowLimiter.allow().allowed());
    }

    @Test
    void throwNegativeNumberOfRequests() {
        int requests = -1;
        long windowDurationInMillis = 1_000;
        FakeTimeSource timeSource = new FakeTimeSource();
        assertThrows(IllegalArgumentException.class, () -> new FixedWindowLimiter(requests,windowDurationInMillis,timeSource));
    }

    @Test
    void throwNegativeOrZeroFixedWindowDuration() {
        int requests = 1;
        long windowDurationInMillis = 0;
        FakeTimeSource timeSource = new FakeTimeSource();
        assertThrows(IllegalArgumentException.class, () -> new FixedWindowLimiter(requests,windowDurationInMillis,timeSource));
        long negativeWindowDurationInMillis = -1;
        assertThrows(IllegalArgumentException.class, () -> new FixedWindowLimiter(requests,negativeWindowDurationInMillis,timeSource));
    }

    @Test
    void blockRequestWithZeroNumberOfRequests() {
        int requests = 0;
        long windowDurationInMillis = 1_000;
        FakeTimeSource timeSource = new FakeTimeSource();
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis,timeSource);
        assertFalse(fixedWindowLimiter.allow().allowed());
    }

    @Test
    void allowTwiceTheLimitAroundWindowEdge() {
        int requests = 3;
        long windowDurationInMillis = 10_000;
        FakeTimeSource timeSource = new FakeTimeSource();
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis,timeSource);
        timeSource.advance(9_900);
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertTrue(fixedWindowLimiter.allow().allowed());
        timeSource.advance(100);
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertTrue(fixedWindowLimiter.allow().allowed());
        assertFalse(fixedWindowLimiter.allow().allowed());
    }

    @Test
    void multipleThreadsCannotExceedLimit() throws InterruptedException {
        int requests = 1000;
        long windowDurationInMillis = 10_000;
        FakeTimeSource timeSource = new FakeTimeSource();
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis,timeSource);
        int numberOfThreads = 10;
        int totalNumberOfCallsPerThread = 1000;
        AtomicInteger totalCallsAllowed = new AtomicInteger(0);
        List<Thread> callingThreads = new ArrayList<>();
        for(int numThread = 0; numThread < numberOfThreads; numThread++) {
            Thread worker = new Thread(() -> {
                for(int numCall = 0; numCall < totalNumberOfCallsPerThread; numCall++) {
                    if(fixedWindowLimiter.allow().allowed()) {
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
        assertEquals(requests,totalCallsAllowed.get());
    }

    @Test
    void remainingCountDecreases() {
        int requests = 3;
        long windowDurationInMillis = 10_000;
        FakeTimeSource timeSource = new FakeTimeSource();
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis,timeSource);
        LimitDecision expectedLimitDecision1 = new LimitDecision(true,2,0);
        LimitDecision actualLimitDecision1 = fixedWindowLimiter.allow();
        assertEquals(expectedLimitDecision1, actualLimitDecision1);
        LimitDecision expectedLimitDecision2 = new LimitDecision(true,1,0);
        LimitDecision actualLimitDecision2 = fixedWindowLimiter.allow();
        assertEquals(expectedLimitDecision2, actualLimitDecision2);
        LimitDecision expectedLimitDecision3 = new LimitDecision(true,0,0);
        LimitDecision actualLimitDecision3 = fixedWindowLimiter.allow();
        assertEquals(expectedLimitDecision3, actualLimitDecision3);
    }

    @Test
    void waitLastsTillWindowEnds() {
        int requests = 2;
        long windowDurationInMillis = 10_000;
        FakeTimeSource timeSource = new FakeTimeSource();
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis,timeSource);
        LimitDecision expectedLimitDecision1 = new LimitDecision(true,1,0);
        LimitDecision actualLimitDecision1 = fixedWindowLimiter.allow();
        assertEquals(expectedLimitDecision1, actualLimitDecision1);
        timeSource.advance(7000);
        LimitDecision expectedLimitDecision2 = new LimitDecision(true,0,0);
        LimitDecision actualLimitDecision2 = fixedWindowLimiter.allow();
        assertEquals(expectedLimitDecision2, actualLimitDecision2);
        LimitDecision expectedLimitDecision3 = new LimitDecision(false,0,3_000);
        LimitDecision actualLimitDecision3 = fixedWindowLimiter.allow();
        assertEquals(expectedLimitDecision3, actualLimitDecision3);
    }

    @Test
    void waitIsCorrectAfterReset() {
        int requests = 0;
        long windowDurationInMillis = 10_000;
        FakeTimeSource timeSource = new FakeTimeSource();
        FixedWindowLimiter fixedWindowLimiter = new FixedWindowLimiter(requests,windowDurationInMillis,timeSource);
        LimitDecision expectedLimitDecision1 = new LimitDecision(false,0,10_000);
        LimitDecision actualLimitDecision1 = fixedWindowLimiter.allow();
        assertEquals(expectedLimitDecision1, actualLimitDecision1);
        timeSource.advance(12_000);
        LimitDecision expectedLimitDecision2 = new LimitDecision(false,0,10_000);
        LimitDecision actualLimitDecision2 = fixedWindowLimiter.allow();
        assertEquals(expectedLimitDecision2, actualLimitDecision2);
        timeSource.advance(3_000);
        LimitDecision expectedLimitDecision3 = new LimitDecision(false,0,7_000);
        LimitDecision actualLimitDecision3 = fixedWindowLimiter.allow();
        assertEquals(expectedLimitDecision3, actualLimitDecision3);
    } 
}
