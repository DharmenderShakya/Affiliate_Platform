package com.affiliate.service.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

// Bounded, TTL-based cache for frequently-read, rarely-written data such as
// resolved setting values (SettingServiceImpl.getSettingValue) - Caffeine
// over the JDK-default ConcurrentMapCacheManager because an unbounded cache
// with no eviction isn't production-appropriate.
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String SETTINGS_CACHE = "settingValues";

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(SETTINGS_CACHE);
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .maximumSize(1000));
        return cacheManager;
    }
}
