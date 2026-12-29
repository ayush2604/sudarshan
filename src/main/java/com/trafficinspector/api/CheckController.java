package com.trafficinspector.api;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.trafficinspector.limiter.LimitDecision;
import com.trafficinspector.limiter.PerUserLimiter;

import jakarta.validation.Valid;

@RestController
class CheckController {
    private final PerUserLimiter perUserLimiter;

    CheckController(PerUserLimiter perUserLimiter) {
        this.perUserLimiter = perUserLimiter;
    }

    @PostMapping("/v1/check")
    CheckResponse check(@Valid @RequestBody CheckRequest request) {
        LimitDecision limitDecision = this.perUserLimiter.allow(request.userId());
        return CheckResponse.from(limitDecision);
    }
}
