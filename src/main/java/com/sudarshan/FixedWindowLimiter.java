package com.sudarshan;

class FixedWindowLimiter {
    private int numberOfRequestsMade;
    private final int numberOfRequestsAllowed;
    private long currentWindowStartTimestamp;
    private final long windowDurationInMillis;
    FixedWindowLimiter(int numberOfRequestsAllowed, long windowDurationInMillis) {
        if(numberOfRequestsAllowed < 0) {
            throw new IllegalArgumentException("Number of allowed requests cannot be negative.");
        }
        if(windowDurationInMillis <= 0) {
            throw new IllegalArgumentException("Window duration should be positive.");
        }
        this.numberOfRequestsMade = 0;
        this.numberOfRequestsAllowed = numberOfRequestsAllowed;
        this.currentWindowStartTimestamp = System.currentTimeMillis();
        this.windowDurationInMillis = windowDurationInMillis;
    }
    public boolean allow() {
        long requestTimestamp = System.currentTimeMillis();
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
