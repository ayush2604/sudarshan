package com.trafficinspector.customer;

import java.time.Instant;

record CustomerResponse(long id, String name, String email, Instant createdAt) {}
