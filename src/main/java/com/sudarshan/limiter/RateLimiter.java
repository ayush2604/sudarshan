package com.sudarshan.limiter;

interface RateLimiter {
    LimitDecision allow();
}
