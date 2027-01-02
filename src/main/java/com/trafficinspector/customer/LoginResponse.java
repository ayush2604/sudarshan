package com.trafficinspector.customer;

import java.time.Instant;

record LoginResponse(String token, Instant expiresAt) {
    @Override
    public String toString() {
        String message = "LoginResponse[token=****,expiresAt=" + expiresAt + "]";
        return message;
    }
}
