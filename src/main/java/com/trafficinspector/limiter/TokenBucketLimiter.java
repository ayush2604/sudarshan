package com.trafficinspector.limiter;

class TokenBucketLimiter implements RateLimiter {
    private double availableTokens;
    private long lastRefillTimestamp;
    private final double refillRatePerMillis;
    private final double maxTokens;
    private final TimeSource timeSource;
    TokenBucketLimiter(double maxTokens, double refillRatePerMillis, TimeSource timeSource) {
        if(refillRatePerMillis <= 0) {
            throw new IllegalArgumentException("Token refill rate should be greater than zero.");
        }
        if(maxTokens < 0) {
            throw new IllegalArgumentException("Max allowed tokens should not be negative.");
        }
        this.availableTokens = maxTokens;
        this.timeSource = timeSource;
        this.lastRefillTimestamp = this.timeSource.currentTimeMillis();
        this.refillRatePerMillis = refillRatePerMillis;
        this.maxTokens = maxTokens;
    }

    @Override
    public synchronized LimitDecision allow() {
        long requestTimestamp = timeSource.currentTimeMillis();
        long durationElapsed = requestTimestamp - this.lastRefillTimestamp;
        double tokensToAdd = durationElapsed * this.refillRatePerMillis;
        this.availableTokens = Math.min(this.maxTokens,this.availableTokens+tokensToAdd);
        this.lastRefillTimestamp = requestTimestamp;
        if(this.availableTokens >= 1) {
            this.availableTokens--;
            return new LimitDecision(true, (int)this.availableTokens, 0);
        }
        else {
            return new LimitDecision(false, 0, (long)Math.ceil((1.0D - this.availableTokens)/this.refillRatePerMillis));
        }
    }
}
