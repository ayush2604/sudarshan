package com.sudarshan;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class PerUserLimiterTest {

    @Test
    void sameUserKeepsTheirLimit() {
        FakeTimeSource timeSource = new FakeTimeSource();
        PerUserLimiter perUserLimiter = new PerUserLimiter(
            () -> new TokenBucketLimiter(3,0.001,timeSource)
        );
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertFalse(perUserLimiter.allow("AAAAA"));
        timeSource.advance(1_000);
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertFalse(perUserLimiter.allow("AAAAA"));
    }

    @Test
    void usersDoNotAffectEachOther() {
        FakeTimeSource timeSource = new FakeTimeSource();
        PerUserLimiter perUserLimiter = new PerUserLimiter(
            () -> new TokenBucketLimiter(3,0.001,timeSource)
        );
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertFalse(perUserLimiter.allow("AAAAA"));
        assertTrue(perUserLimiter.allow("BBBBB"));
        timeSource.advance(1_000);
        assertTrue(perUserLimiter.allow("BBBBB"));
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertFalse(perUserLimiter.allow("AAAAA"));
    }

    @Test
    void worksWithFixedWindowLimiter() {
        FakeTimeSource timeSource = new FakeTimeSource();
        PerUserLimiter perUserLimiter = new PerUserLimiter(
            () -> new FixedWindowLimiter(3,1000,timeSource)
        );
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertFalse(perUserLimiter.allow("AAAAA"));
        assertTrue(perUserLimiter.allow("BBBBB"));
        timeSource.advance(1_000);
        assertTrue(perUserLimiter.allow("BBBBB"));
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertTrue(perUserLimiter.allow("AAAAA"));
        assertFalse(perUserLimiter.allow("AAAAA"));
    }
}
