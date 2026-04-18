package com.cosmicdeflation.cryptogenerator.utils;

import com.cosmicdeflation.cryptogenerator.dto.CandleStickDto;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class CacheCandlestickKeyGenerator {


    public String generateCacheKey(CandleStickDto candleStickDto) {
        return generateCacheKeyCommon(
                candleStickDto.getOpenTime(),
                candleStickDto.getCloseTime(),
                candleStickDto.getBaseAsset(),
                candleStickDto.getQuoteAsset(),
                candleStickDto.getInterval(),
                candleStickDto.getExchange().toString(),
                candleStickDto.getMarket().toString()
        );
    }

    public String generateCacheKey(Date openTime, Date closeTime, String baseAsset, String quoteAsset,
                                   String interval, String exchange, String market) {
        return generateCacheKeyCommon(openTime, closeTime, baseAsset, quoteAsset, interval, exchange, market);
    }

    private String generateCacheKeyCommon(Date openTime, Date closeTime, String baseAsset, String quoteAsset,
                                          String interval, String exchange, String market) {
        return String.join(":",
                String.valueOf(openTime.getTime()),
                String.valueOf(closeTime.getTime()),
                baseAsset,
                quoteAsset,
                interval,
                exchange,
                market
        );
    }
}
