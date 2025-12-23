package com.gateway;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RateLimiter {
    private final Cache<String, Integer> requestCounts =
            CacheBuilder.newBuilder()
                    .maximumSize(1000)
                    .expireAfterWrite(1, TimeUnit.MINUTES)
                    .build();

    private final int MAX_REQUESTS = 10; // per minute

    public boolean isAllowed(String clientId) {
        Integer count = requestCounts.getIfPresent(clientId);
        if (count == null) {
            requestCounts.put(clientId, 1);
            return true;
        }
        if (count >= MAX_REQUESTS) return false;
        requestCounts.put(clientId, count + 1);
        return true;
    }
}
