package com.trafficinspector.limiter;

public record LimitDecision( boolean allowed, int remaining, long retryAfterMillis ) {}
