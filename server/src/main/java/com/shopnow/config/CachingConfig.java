package com.shopnow.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
@RequiredArgsConstructor
public class CachingConfig {

    private final RedisConnectionFactory redisConnectionFactory;

    /**
     * L1 Cache (Caffeine - In-Memory)
     * Fast local caching for frequently accessed data
     */
    @Bean(name = "caffeineCacheManager")
    public CacheManager caffeineCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                "products",
                "products_category",
                "products_search",
                "product_detail",
                "trending_products",
                "category_recommendations",
                "collaborative_recommendations",
                "frequently_bought_together",
                "search_suggestions",
                "trending_searches",
                "recommendations",
                "low_stock_products",
                "out_of_stock_products",
                "inventory_forecast");

        cacheManager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .maximumSize(1000)
                .recordStats());

        return cacheManager;
    }

    /**
     * L2 Cache (Redis - Distributed)
     * For sharing cache across multiple instances
     */
    @Bean(name = "redisCacheManager")
    public CacheManager redisCacheManager() {
        return RedisCacheManager.create(redisConnectionFactory);
    }

    /**
     * Tiered cache configuration
     * - Hot data in Caffeine (fast)
     * - Warm data in Redis (distributed)
     * - Cold data fetched from database
     */
    @Bean
    public CacheConfig cacheConfig() {
        return new CacheConfig();
    }

    public static class CacheConfig {
        public static final long CAFFEINE_EXPIRY_MINUTES = 30;
        public static final long REDIS_EXPIRY_MINUTES = 60;
        public static final int CAFFEINE_MAX_SIZE = 1000;

        // Cache key patterns
        public static final String PRODUCT_CACHE = "product:";
        public static final String CATEGORY_CACHE = "category:";
        public static final String SEARCH_CACHE = "search:";
        public static final String TRENDING_CACHE = "trending:";
        public static final String RECOMMENDATION_CACHE = "recommendation:";
        public static final String INVENTORY_CACHE = "inventory:";
        public static final String ANALYTICS_CACHE = "analytics:";
    }
}
