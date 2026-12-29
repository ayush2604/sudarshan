package com.trafficinspector.limiter;

class FakeTimeSource implements TimeSource {
    private long currentTime = 0;

    @Override
    public long currentTimeMillis() {
        return this.currentTime;
    }
    public void advance(long timeInMillis) {
        this.currentTime += timeInMillis;
    }
}
