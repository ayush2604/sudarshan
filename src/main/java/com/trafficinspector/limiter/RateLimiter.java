package com.trafficinspector.limiter;

interface RateLimiter {
    LimitDecision allow();
}
