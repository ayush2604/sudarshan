package com.trafficinspector.api;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.trafficinspector.limiter.PerUserLimiter;
import com.trafficinspector.limiter.LimitDecision;

@RestController
class CheckController {
    private final PerUserLimiter perUserLimiter;

    CheckController(PerUserLimiter perUserLimiter) {
        this.perUserLimiter = perUserLimiter;
    }

    @PostMapping("/v1/check")
    CheckResponse check(@RequestBody CheckRequest request) {
        LimitDecision limitDecision = this.perUserLimiter.allow(request.userId());
        return new CheckResponse(limitDecision.allowed(), limitDecision.remaining(), (Long)limitDecision.retryAfterMillis()/1000L);
    }
}
