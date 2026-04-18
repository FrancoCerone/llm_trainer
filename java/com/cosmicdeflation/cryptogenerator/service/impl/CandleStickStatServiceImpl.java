package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.service.CandleStickStatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CandleStickStatServiceImpl implements CandleStickStatService {

    private final CandleStickService candleStickService;

    @Override
    public CandleStickStat getCandleStickStat(TradingStrategy strategy) throws AssetServiceException {
        return getCandleStickStat(
                strategy.getStartDate(),
                strategy.getEndDate(),
                strategy.getBaseAsset(),
                strategy.getQuoteAsset(),
                Exchange.valueOf(strategy.getExchange()),
                Market.valueOf(strategy.getMarket()),
                strategy.getIntervalType()
        );
    }

    @Override
    public CandleStickStat getCandleStickStat(Date startDate, Date endDate, String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) throws AssetServiceException {

        List<CandleStickDto> candleSticks = candleStickService.getCandleSticks(startDate, endDate, baseAsset, quoteAsset, exchange, market, intervalType);

        Map<String, StatElement> stats = new HashMap<>();

        Decimal minOpen = candleSticks.stream().map(CandleStickDto::getOpen).min(Decimal::compareTo).orElseThrow();
        Decimal maxOpen = candleSticks.stream().map(CandleStickDto::getOpen).max(Decimal::compareTo).orElseThrow();
        Decimal averageOpen = candleSticks.stream().map(CandleStickDto::getOpen).reduce(Decimal.ZERO, Decimal::add).divide(Decimal.valueOf(candleSticks.size()));

        StatElement openStat = StatElement.builder().min(minOpen).max(maxOpen).average(averageOpen).build();
        stats.put(CandleStickStat.OPEN, openStat);

        Decimal minClose = candleSticks.stream().map(CandleStickDto::getClose).min(Decimal::compareTo).orElseThrow();
        Decimal maxClose = candleSticks.stream().map(CandleStickDto::getClose).max(Decimal::compareTo).orElseThrow();
        Decimal averageClose = candleSticks.stream().map(CandleStickDto::getClose).reduce(Decimal.ZERO, Decimal::add).divide(Decimal.valueOf(candleSticks.size()));

        StatElement closeStat = StatElement.builder().min(minClose).max(maxClose).average(averageClose).build();
        stats.put(CandleStickStat.CLOSE, closeStat);

        Decimal minHigh = candleSticks.stream().map(CandleStickDto::getHigh).min(Decimal::compareTo).orElseThrow();
        Decimal maxHigh = candleSticks.stream().map(CandleStickDto::getHigh).max(Decimal::compareTo).orElseThrow();
        Decimal averageHigh = candleSticks.stream().map(CandleStickDto::getHigh).reduce(Decimal.ZERO, Decimal::add).divide(Decimal.valueOf(candleSticks.size()));

        StatElement highStat = StatElement.builder().min(minHigh).max(maxHigh).average(averageHigh).build();
        stats.put(CandleStickStat.HIGH, highStat);


        Decimal minLow = candleSticks.stream().map(CandleStickDto::getLow).min(Decimal::compareTo).orElseThrow();
        Decimal maxLow = candleSticks.stream().map(CandleStickDto::getLow).max(Decimal::compareTo).orElseThrow();
        Decimal averageLow = candleSticks.stream().map(CandleStickDto::getLow).reduce(Decimal.ZERO, Decimal::add).divide(Decimal.valueOf(candleSticks.size()));

        StatElement lowStat = StatElement.builder().min(minLow).max(maxLow).average(averageLow).build();
        stats.put(CandleStickStat.LOW, lowStat);

        Decimal minVolume = candleSticks.stream().map(CandleStickDto::getVolume).min(Decimal::compareTo).orElseThrow();
        Decimal maxVolume = candleSticks.stream().map(CandleStickDto::getVolume).max(Decimal::compareTo).orElseThrow();
        Decimal averageVolume = candleSticks.stream().map(CandleStickDto::getVolume).reduce(Decimal.ZERO, Decimal::add).divide(Decimal.valueOf(candleSticks.size()));

        StatElement volumeStat = StatElement.builder().min(minVolume).max(maxVolume).average(averageVolume).build();
        stats.put(CandleStickStat.VOLUME, volumeStat);


        return CandleStickStat.builder()
                .startDate(startDate)
                .endDate(endDate)
                .baseAsset(baseAsset)
                .quoteAsset(quoteAsset)
                .interval(intervalType)
                .exchange(exchange)
                .market(market)
                .stats(stats)
                .build();
    }
}
