package com.visitly.userservice.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CacheConfig {

    public static final String CURRENT_USER_CACHE = "currentUser";

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager(CURRENT_USER_CACHE);
    }
}

