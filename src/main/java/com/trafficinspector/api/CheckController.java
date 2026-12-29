package com.trafficinspector.api;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
class CheckController {
    @PostMapping("/v1/check")
    CheckResponse check(@RequestBody CheckRequest request) {
        return new CheckResponse(true,2,null);
    }
}