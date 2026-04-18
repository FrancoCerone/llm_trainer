package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.client.AssetServiceFeignClient;
import com.cosmicdeflation.cryptogenerator.configuration.CacheConfig;
import com.cosmicdeflation.cryptogenerator.dto.ExchangeInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AssetServiceCacheDecorator {

    private final AssetServiceFeignClient assetServiceFeignClient;

    @Cacheable(
        value = CacheConfig.EXCHANGE_INFO_CACHE_NAME,
        key = "#baseAsset + '-' + #quoteAsset + '-' + #exchange + '-' + #market"
    )
    public ExchangeInfo getExchangeInfo(String baseAsset, String quoteAsset, String exchange, String market) {
        return assetServiceFeignClient.getExchangeInfo(baseAsset, quoteAsset, exchange, market);
    }
}
