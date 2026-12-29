package com.trafficinspector.api;

import com.trafficinspector.limiter.LimitDecision;

record CheckResponse(boolean allowed, int remaining, Long retryAfterSeconds) {
    static CheckResponse from(LimitDecision limitDecision) {
        long retryAfter = (long)(Math.ceil(limitDecision.retryAfterMillis()/1000.0));
        Long retryAfterOrNull = retryAfter;
        if(limitDecision.allowed()) {
            retryAfterOrNull = null;
        }
        return new CheckResponse(
            limitDecision.allowed(), 
            limitDecision.remaining(), 
            retryAfterOrNull
        );
    }
}
