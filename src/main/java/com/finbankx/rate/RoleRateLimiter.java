package com.finbankx.rate;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simple in-memory rate limiter per role.
 * For production, replace with bucket4j/Redis or similar.
 */
@Component
public class RoleRateLimiter {

    private record Window(AtomicInteger count, long windowStartMs) {}

    private final Map<String, Integer> limitsPerRole = Map.of(
            "CUSTOMER", 30,
            "BANKER", 60,
            "OPS", 120,
            "ADMIN", 120
    );

    private final Map<String, Window> buckets = new ConcurrentHashMap<>();
    private final long windowMs = 60_000L;

    public void check(String role) {
        int limit = limitsPerRole.getOrDefault(role, 60);
        long now = Instant.now().toEpochMilli();
        Window window = buckets.compute(role, (k, v) -> {
            if (v == null || now - v.windowStartMs() >= windowMs) {
                return new Window(new AtomicInteger(0), now);
            }
            return v;
        });
        int current = window.count().incrementAndGet();
        if (current > limit) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded");
        }
    }
}

