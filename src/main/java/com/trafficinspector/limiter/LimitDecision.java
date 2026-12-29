package com.trafficinspector.limiter;

record LimitDecision( boolean allowed, int remaining, long retryAfterMillis ) {}
