package org.example.ratelimiter;

public class InMemoryBucketState {

    private long tokens;
    private long lastRefillTimestampMillis;

    public InMemoryBucketState(long initialTokens, long lastRefillTimestampMillis) {
        this.tokens = initialTokens;
        this.lastRefillTimestampMillis = lastRefillTimestampMillis;
    }

    public void refill(long nowMillis, long capacity, double refillTokensPerMillis) {
        if (nowMillis <= lastRefillTimestampMillis) {
            return;
        }
        long elapsed = nowMillis - lastRefillTimestampMillis;
        long tokensToAdd = (long) (elapsed * refillTokensPerMillis);
        if (tokensToAdd > 0) {
            tokens = Math.min(capacity, tokens + tokensToAdd);
            lastRefillTimestampMillis = nowMillis;
        }
    }

    public void consumeOne() {
        if (tokens > 0) {
            tokens--;
        }
    }

    public long getTokens() {
        return tokens;
    }

    public long computeRetryAfterMillis(long capacity, double refillTokensPerMillis) {
        if (refillTokensPerMillis <= 0) {
            return Long.MAX_VALUE;
        }
        long missing = Math.max(1, capacity - tokens);
        return (long) Math.ceil(missing / refillTokensPerMillis);
    }
}