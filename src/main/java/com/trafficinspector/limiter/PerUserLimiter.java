package com.trafficinspector.limiter;

import java.util.function.Supplier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PerUserLimiter {
    private final Supplier<RateLimiter> limiterFactory;
    private final Map<String,RateLimiter> limitersByUser = new ConcurrentHashMap<>();
    public PerUserLimiter(Supplier<RateLimiter> limiterFactory) {
        this.limiterFactory = limiterFactory;
    }
    public LimitDecision allow(String userId) {
        RateLimiter rateLimiter = limitersByUser.computeIfAbsent(userId, id -> limiterFactory.get());
        return rateLimiter.allow();
    }
}
