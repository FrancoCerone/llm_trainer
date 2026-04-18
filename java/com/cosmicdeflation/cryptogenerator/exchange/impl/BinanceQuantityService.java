package com.cosmicdeflation.cryptogenerator.exchange.impl;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.ExchangeInfo;
import com.cosmicdeflation.cryptogenerator.service.AssetServiceCacheDecorator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class BinanceQuantityService {

    private final AssetServiceCacheDecorator assetServiceCacheDecorator;

    public Decimal normalizeQuantity(String baseAsset, String quoteAsset, String exchange, String market, Decimal quantity) {
        ExchangeInfo exchangeInfo = assetServiceCacheDecorator.getExchangeInfo(baseAsset, quoteAsset, exchange, market);
        Decimal[] dividerAndRemainder = quantity.divideAndRemainder(exchangeInfo.getLotStepSize());
        Decimal quotient = dividerAndRemainder[0];
        return quotient.multiply(exchangeInfo.getLotStepSize());
    }
}
