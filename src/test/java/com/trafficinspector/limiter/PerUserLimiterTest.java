package com.trafficinspector.limiter;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;

import java.util.concurrent.atomic.AtomicInteger;

class PerUserLimiterTest {

    @Test
    void sameUserKeepsTheirLimit() {
        FakeTimeSource timeSource = new FakeTimeSource();
        PerUserLimiter perUserLimiter = new PerUserLimiter(
            () -> new TokenBucketLimiter(3,0.001,timeSource)
        );
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertFalse(perUserLimiter.allow("AAAAA").allowed());
        timeSource.advance(1_000);
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertFalse(perUserLimiter.allow("AAAAA").allowed());
    }

    @Test
    void usersDoNotAffectEachOther() {
        FakeTimeSource timeSource = new FakeTimeSource();
        PerUserLimiter perUserLimiter = new PerUserLimiter(
            () -> new TokenBucketLimiter(3,0.001,timeSource)
        );
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertFalse(perUserLimiter.allow("AAAAA").allowed());
        assertTrue(perUserLimiter.allow("BBBBB").allowed());
        timeSource.advance(1_000);
        assertTrue(perUserLimiter.allow("BBBBB").allowed());
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertFalse(perUserLimiter.allow("AAAAA").allowed());
    }

    @Test
    void worksWithFixedWindowLimiter() {
        FakeTimeSource timeSource = new FakeTimeSource();
        PerUserLimiter perUserLimiter = new PerUserLimiter(
            () -> new FixedWindowLimiter(3,1000,timeSource)
        );
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertFalse(perUserLimiter.allow("AAAAA").allowed());
        assertTrue(perUserLimiter.allow("BBBBB").allowed());
        timeSource.advance(1_000);
        assertTrue(perUserLimiter.allow("BBBBB").allowed());
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertTrue(perUserLimiter.allow("AAAAA").allowed());
        assertFalse(perUserLimiter.allow("AAAAA").allowed());
    }

    @Test
    void multipleThreadsCannotExceedLimit() throws InterruptedException {
        long maxTokens = 1;
        double refillRatePerMillis = 0.01;
        FakeTimeSource timeSource = new FakeTimeSource();
        PerUserLimiter perUserLimiter = new PerUserLimiter(
            () -> new TokenBucketLimiter(maxTokens,refillRatePerMillis,timeSource)
        );
        int totalNumberOfUsers = 1000;
        int numberOfThreads = 10;
        AtomicInteger totalCallsAllowed = new AtomicInteger(0);
        List<Thread> callingThreads = new ArrayList<>();
        for(int numThread = 0; numThread < numberOfThreads; numThread++) {
            Thread worker = new Thread(() -> {
                for(int numCall = 0; numCall < totalNumberOfUsers; numCall++) {
                    String username = "User" + Integer.toString(numCall);
                    if(perUserLimiter.allow(username).allowed()) {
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
        assertEquals(maxTokens*totalNumberOfUsers,totalCallsAllowed.get());
    }

    @Test
    void eachUserHasOwnRemainingCount() {
        FakeTimeSource timeSource = new FakeTimeSource();
        PerUserLimiter perUserLimiter = new PerUserLimiter(
            () -> new FixedWindowLimiter(3,1000,timeSource)
        );
        LimitDecision limitDecision1 = perUserLimiter.allow("AAAAA");
        assertEquals(2, limitDecision1.remaining());
        LimitDecision limitDecision2 = perUserLimiter.allow("AAAAA");
        assertEquals(1, limitDecision2.remaining());
        LimitDecision limitDecision3 = perUserLimiter.allow("BBBBB");
        assertEquals(2 ,limitDecision3.remaining());
    }
}
