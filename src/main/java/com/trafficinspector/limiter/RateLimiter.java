package com.trafficinspector.limiter;

public interface RateLimiter {
    LimitDecision allow();
}
