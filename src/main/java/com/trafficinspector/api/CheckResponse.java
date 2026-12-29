package com.trafficinspector.api;

record CheckResponse(boolean allowed, int remaining, Long retryAfterSeconds) {}
