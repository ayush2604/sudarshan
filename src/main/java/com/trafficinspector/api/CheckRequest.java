package com.trafficinspector.api;

import jakarta.validation.constraints.NotBlank;

record CheckRequest(@NotBlank String rule, @NotBlank String userId) {}
