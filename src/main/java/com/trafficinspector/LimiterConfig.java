package com.trafficinspector;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;

import com.trafficinspector.limiter.PerUserLimiter;
import com.trafficinspector.limiter.TimeSource;
import com.trafficinspector.limiter.SystemTimeSource;
import com.trafficinspector.limiter.FixedWindowLimiter;

@Configuration
class LimiterConfig {
    @Bean
    PerUserLimiter getFixedWindowLimiter() {
        int requestsPerMinute = 5;
        long windowDurationInMillis = 60*1_000;
        TimeSource timeSource = new SystemTimeSource();
        return new PerUserLimiter(
            () -> new FixedWindowLimiter(requestsPerMinute,windowDurationInMillis,timeSource)
        );
    }
}