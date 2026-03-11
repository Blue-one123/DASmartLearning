package com.smartlearning.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Cache configuration for the application
 * Uses Caffeine cache with TTL of 5 minutes for statistics
 */
@Configuration
public class CacheConfig {

    public static final String QUESTION_STATISTICS_CACHE = "questionStatistics";
    public static final String ALL_QUESTION_STATISTICS_CACHE = "allQuestionStatistics";
    public static final String TOPIC_STATISTICS_CACHE = "topicStatistics";
    public static final String STUDENT_STATISTICS_CACHE = "studentStatistics";

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
            QUESTION_STATISTICS_CACHE,
            ALL_QUESTION_STATISTICS_CACHE,
            TOPIC_STATISTICS_CACHE,
            STUDENT_STATISTICS_CACHE
        );
        
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)  // TTL: 5 minutes as per requirements
            .maximumSize(1000)                       // Maximum cache entries
            .recordStats());                         // Enable statistics for monitoring
        
        return cacheManager;
    }
}
