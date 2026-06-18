package com.chatbot.ratelimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class RateLimiterService {

    @Value("${chatbot.rate-limit.requests-per-minute:20}")
    private int requestsPerMinute;

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public boolean tryConsume(String userId) {
        return buckets.computeIfAbsent(userId, this::newBucket).tryConsume(1);
    }

    public long availableTokens(String userId) {
        Bucket bucket = buckets.get(userId);
        return bucket == null ? requestsPerMinute : bucket.getAvailableTokens();
    }

    private Bucket newBucket(String userId) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(requestsPerMinute)
                .refillGreedy(requestsPerMinute, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(limit).build();
    }
}
