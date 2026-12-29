package com.trafficinspector.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.trafficinspector.limiter.LimitDecision;

class CheckResponseTest {

    @Test
    void partOfSecondRoundUp() {
        LimitDecision limitDecision = new LimitDecision(false,0,1_200);
        CheckResponse checkResponse = CheckResponse.from(limitDecision);
        assertEquals(2, checkResponse.retryAfterSeconds());
    }

    @Test 
    void secondRoundUpWhenLessThanSecond() {
        LimitDecision limitDecision = new LimitDecision(false,0,400);
        CheckResponse checkResponse = CheckResponse.from(limitDecision);
        assertEquals(1, checkResponse.retryAfterSeconds());
    }

    @Test 
    void secondRoundWhenExactSecond() {
        LimitDecision limitDecision = new LimitDecision(false,0,3_000);
        CheckResponse checkResponse = CheckResponse.from(limitDecision);
        assertEquals(3, checkResponse.retryAfterSeconds());
    }

    @Test 
    void allowedRequestWithNoWait() {
        LimitDecision limitDecision = new LimitDecision(true,2,0);
        CheckResponse checkResponse = CheckResponse.from(limitDecision);
        assertNull(checkResponse.retryAfterSeconds());
    }
}