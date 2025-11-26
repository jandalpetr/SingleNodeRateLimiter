package org.example.ratelimiter;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TokenBucketRateLimiter implements RateLimiter {

    private final long capacity;
    private final double refillTokensPerMillis;
    private final Clock clock;

    private final Map<String, InMemoryBucketState> buckets = new ConcurrentHashMap<>();

    public TokenBucketRateLimiter(long capacity, long refillTokensPerSecond) {
        this(capacity, refillTokensPerSecond, Clock.systemUTC());
    }

    public TokenBucketRateLimiter(long capacity, long refillTokensPerSecond, Clock clock) {
        this.capacity = capacity;
        this.refillTokensPerMillis = (double) refillTokensPerSecond / 1000.0;
        this.clock = clock;
    }

    @Override
    public RateLimitResult allowRequest(String clientId) {
        long now = clock.millis();

        InMemoryBucketState state = buckets.computeIfAbsent(
                clientId,
                id -> new InMemoryBucketState(capacity, now)
        );

        // thread-safe aktualizace: synchronizujeme per klient
        synchronized (state) {
            state.refill(now, capacity, refillTokensPerMillis);

            if (state.getTokens() > 0) {
                state.consumeOne();
                long remaining = state.getTokens();
                return RateLimitResult.allowed(remaining, capacity);
            } else {
                long retryAfterMillis = state.computeRetryAfterMillis(capacity, refillTokensPerMillis);
                return RateLimitResult.rejected(
                        java.time.Duration.ofMillis(retryAfterMillis),
                        state.getTokens(),
                        capacity
                );
            }
        }
    }
}
