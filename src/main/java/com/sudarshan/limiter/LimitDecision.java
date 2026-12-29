package com.sudarshan.limiter;

record LimitDecision( boolean allowed, int remaining, long retryAfterMillis ) {}
