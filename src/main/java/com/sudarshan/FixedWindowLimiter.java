package com.sudarshan;

class FixedWindowLimiter {
    private int numberOfRequestsMade;
    private final int numberOfRequestsAllowed;
    private long currentWindowStartTimestamp;
    private final long windowDuration;
    FixedWindowLimiter(int numberOfRequestsAllowed, long windowDuration) {
        this.numberOfRequestsMade = 0;
        this.numberOfRequestsAllowed = numberOfRequestsAllowed;
        this.currentWindowStartTimestamp = System.currentTimeMillis();
        this.windowDuration = windowDuration;
    }
    public boolean allow() {
        long requestTimestamp = System.currentTimeMillis();
        long durationElapsed = requestTimestamp - this.currentWindowStartTimestamp;
        if(durationElapsed >= this.windowDuration) {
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