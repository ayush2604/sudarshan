package com.sudarshan;

import java.util.function.Supplier;
import java.util.Map;
import java.util.HashMap;

class PerUserLimiter {
    private final Supplier<RateLimiter> limiterFactory;
    private final Map<String,RateLimiter> limitersByUser = new HashMap<>();
    PerUserLimiter(Supplier<RateLimiter> limiterFactory) {
        this.limiterFactory = limiterFactory;
    }
    public boolean allow(String userId) {
        RateLimiter rateLimiter = limitersByUser.get(userId);
        if(rateLimiter == null) {
            rateLimiter = limiterFactory.get();
            limitersByUser.put(userId,rateLimiter);
        }
        return rateLimiter.allow();
    }
}
