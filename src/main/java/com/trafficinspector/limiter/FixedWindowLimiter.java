package com.trafficinspector.limiter;

public class FixedWindowLimiter implements RateLimiter {
    private int numberOfRequestsMade;
    private final int numberOfRequestsAllowed;
    private long currentWindowStartTimestamp;
    private final long windowDurationInMillis;
    private final TimeSource timeSource;
    public FixedWindowLimiter(int numberOfRequestsAllowed, long windowDurationInMillis, TimeSource timeSource) {
        if(numberOfRequestsAllowed < 0) {
            throw new IllegalArgumentException("Number of allowed requests cannot be negative.");
        }
        if(windowDurationInMillis <= 0) {
            throw new IllegalArgumentException("Window duration should be positive.");
        }
        this.numberOfRequestsMade = 0;
        this.numberOfRequestsAllowed = numberOfRequestsAllowed;
        this.timeSource = timeSource;
        this.currentWindowStartTimestamp = this.timeSource.currentTimeMillis();
        this.windowDurationInMillis = windowDurationInMillis;
    }

    @Override
    public synchronized LimitDecision allow() {
        long requestTimestamp = timeSource.currentTimeMillis();
        long durationElapsed = requestTimestamp - this.currentWindowStartTimestamp;
        if(durationElapsed >= this.windowDurationInMillis) {
            this.numberOfRequestsMade = 0;
            this.currentWindowStartTimestamp = requestTimestamp;
        }
        if(this.numberOfRequestsMade < this.numberOfRequestsAllowed) { 
            this.numberOfRequestsMade++;
            return new LimitDecision(true, this.numberOfRequestsAllowed - this.numberOfRequestsMade , 0);
        }
        else return new LimitDecision(false, 0, this.currentWindowStartTimestamp + this.windowDurationInMillis - requestTimestamp);
    }
}
