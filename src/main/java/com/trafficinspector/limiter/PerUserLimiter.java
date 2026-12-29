package com.trafficinspector.limiter;

import java.util.function.Supplier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class PerUserLimiter {
    private final Supplier<RateLimiter> limiterFactory;
    private final Map<String,RateLimiter> limitersByUser = new ConcurrentHashMap<>();
    PerUserLimiter(Supplier<RateLimiter> limiterFactory) {
        this.limiterFactory = limiterFactory;
    }
    public LimitDecision allow(String userId) {
        RateLimiter rateLimiter = limitersByUser.computeIfAbsent(userId, id -> limiterFactory.get());
        return rateLimiter.allow();
    }
}
