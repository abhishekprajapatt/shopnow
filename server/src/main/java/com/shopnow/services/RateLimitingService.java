package com.shopnow.service;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class RateLimitingService {

    @Value("${ratelimit.requests-per-minute:300}")
    private int requestsPerMinute;

    private final LoadingCache<String, Bucket> cache;

    public RateLimitingService() {
        this.cache = Caffeine.newBuilder()
                .expireAfterAccess(10, TimeUnit.MINUTES)
                .build(key -> createNewBucket());
    }

    /**
     * Check if request is allowed for given key (userId, IP, etc)
     */
    public boolean isAllowed(String key) {
        log.debug("Checking rate limit for key: {}", key);
        Bucket bucket = cache.get(key);
        return bucket.tryConsume(1);
    }

    /**
     * Get remaining tokens for key
     */
    public long getRemainingTokens(String key) {
        Bucket bucket = cache.get(key);
        // use available tokens directly
        return bucket.getAvailableTokens();
    }

    /**
     * Check multiple buckets with different strategies
     */
    public RateLimitStatus checkRateLimit(String userId, String ipAddress, String endpoint) {
        log.debug("Checking comprehensive rate limit for user: {} IP: {} endpoint: {}",
                userId, ipAddress, endpoint);

        boolean userAllowed = isAllowed("user:" + userId);
        boolean ipAllowed = isAllowed("ip:" + ipAddress);
        boolean endpointAllowed = isAllowed("endpoint:" + endpoint);

        RateLimitStatus status = new RateLimitStatus();
        status.setAllowed(userAllowed && ipAllowed && endpointAllowed);
        status.setUserLimited(!userAllowed);
        status.setIpLimited(!ipAllowed);
        status.setEndpointLimited(!endpointAllowed);
        status.setUserRemainingTokens(getRemainingTokens("user:" + userId));
        status.setIpRemainingTokens(getRemainingTokens("ip:" + ipAddress));
        status.setEndpointRemainingTokens(getRemainingTokens("endpoint:" + endpoint));

        if (!status.isAllowed()) {
            log.warn("Rate limit exceeded for user: {}, IP: {}, endpoint: {}", userId, ipAddress, endpoint);
        }

        return status;
    }

    /**
     * Get rate limit headers for response
     */
    public Map<String, String> getRateLimitHeaders(String key) {
        Bucket bucket = cache.get(key);
        return Map.of(
                "X-RateLimit-Limit", String.valueOf(requestsPerMinute),
                "X-RateLimit-Remaining", String.valueOf(getRemainingTokens(key)),
                "X-RateLimit-Reset", String.valueOf(System.currentTimeMillis() + 60000));
    }

    /**
     * Reset rate limit for specific key
     */
    public void resetRateLimit(String key) {
        log.info("Resetting rate limit for key: {}", key);
        cache.invalidate(key);
    }

    /**
     * Clear all rate limit buckets
     */
    public void clearAllRateLimits() {
        log.warn("Clearing all rate limit buckets");
        cache.invalidateAll();
    }

    // ==================== Private Methods ====================

    private Bucket createNewBucket() {
        Bandwidth limit = Bandwidth.classic(requestsPerMinute,
                Refill.intervally(requestsPerMinute, Duration.ofMinutes(1)));
        return Bucket4j.builder()
                .addLimit(limit)
                .build();
    }

    // ==================== Inner Class ====================

    public static class RateLimitStatus {
        private boolean allowed;
        private boolean userLimited;
        private boolean ipLimited;
        private boolean endpointLimited;
        private long userRemainingTokens;
        private long ipRemainingTokens;
        private long endpointRemainingTokens;

        // Getters and Setters
        public boolean isAllowed() {
            return allowed;
        }

        public void setAllowed(boolean allowed) {
            this.allowed = allowed;
        }

        public boolean isUserLimited() {
            return userLimited;
        }

        public void setUserLimited(boolean userLimited) {
            this.userLimited = userLimited;
        }

        public boolean isIpLimited() {
            return ipLimited;
        }

        public void setIpLimited(boolean ipLimited) {
            this.ipLimited = ipLimited;
        }

        public boolean isEndpointLimited() {
            return endpointLimited;
        }

        public void setEndpointLimited(boolean endpointLimited) {
            this.endpointLimited = endpointLimited;
        }

        public long getUserRemainingTokens() {
            return userRemainingTokens;
        }

        public void setUserRemainingTokens(long userRemainingTokens) {
            this.userRemainingTokens = userRemainingTokens;
        }

        public long getIpRemainingTokens() {
            return ipRemainingTokens;
        }

        public void setIpRemainingTokens(long ipRemainingTokens) {
            this.ipRemainingTokens = ipRemainingTokens;
        }

        public long getEndpointRemainingTokens() {
            return endpointRemainingTokens;
        }

        public void setEndpointRemainingTokens(long endpointRemainingTokens) {
            this.endpointRemainingTokens = endpointRemainingTokens;
        }
    }
}
