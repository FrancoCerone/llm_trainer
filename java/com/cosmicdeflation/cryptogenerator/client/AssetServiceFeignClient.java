package com.cosmicdeflation.cryptogenerator.client;

import com.cosmicdeflation.cryptogenerator.dto.ExchangeInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "assetServiceFeignClient",
        url = "${external.asset-service.schema}://${external.asset-service.host}:${external.asset-service.port}"
)
public interface AssetServiceFeignClient {

    @GetMapping("/api/exchange-info")
    ExchangeInfo getExchangeInfo(
        @RequestParam(value = "baseAsset", required = false) String baseAsset,
        @RequestParam(value = "quoteAsset", required = false) String quoteAsset,
        @RequestParam(value = "exchange", required = false) String exchange,
        @RequestParam(value = "market", required = false) String market
    );
}
