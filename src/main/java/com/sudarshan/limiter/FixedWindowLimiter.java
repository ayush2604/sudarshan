package com.sudarshan.limiter;

class FixedWindowLimiter implements RateLimiter {
    private int numberOfRequestsMade;
    private final int numberOfRequestsAllowed;
    private long currentWindowStartTimestamp;
    private final long windowDurationInMillis;
    private final TimeSource timeSource;
    FixedWindowLimiter(int numberOfRequestsAllowed, long windowDurationInMillis, TimeSource timeSource) {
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
    public synchronized boolean allow() {
        long requestTimestamp = timeSource.currentTimeMillis();
        long durationElapsed = requestTimestamp - this.currentWindowStartTimestamp;
        if(durationElapsed >= this.windowDurationInMillis) {
            this.numberOfRequestsMade = 0;
            this.currentWindowStartTimestamp = requestTimestamp;
        }
        if(this.numberOfRequestsMade < this.numberOfRequestsAllowed) { 
            this.numberOfRequestsMade++;
            return true;
        }
        else return false;
    }
}
