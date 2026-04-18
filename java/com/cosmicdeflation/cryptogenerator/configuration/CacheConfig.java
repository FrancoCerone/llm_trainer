package com.cosmicdeflation.cryptogenerator.configuration;

import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CacheConfig {

    public static final String CANDLESTICK_CACHE_NAME = "candlestickCache";
    public static final String TEST_SYMBOL_CACHE_NAME = "testSymbolCache";
    public static final String TEST_START_CACHE_NAME = "testStartCache";
    public static final String GRID_CACHE_NAME = "gridCache";
    public static final String GET_NORMALIZATION_RULE_CACHE_NAME = "getNormalizationRuleCache";
    public static final String EXCHANGE_INFO_CACHE_NAME = "ExchangeInfo";

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager(
                CANDLESTICK_CACHE_NAME,
                TEST_SYMBOL_CACHE_NAME,
                GRID_CACHE_NAME,
                TEST_START_CACHE_NAME,
                GET_NORMALIZATION_RULE_CACHE_NAME,
                EXCHANGE_INFO_CACHE_NAME
        );
    }
}
