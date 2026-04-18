package com.cosmicdeflation.cryptogenerator.strategy.util;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.dto.NormalizationRule;
import com.cosmicdeflation.cryptogenerator.dto.request.SymbolDto;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SymbolNotFoundException;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Log4j2
@Component
public class StrategyUtil {
    private CandleStickService candleStickService;

    public StrategyUtil(CandleStickService candleStickService) {
        this.candleStickService = candleStickService;
    }


    public static int calculateFrequencyByTimeExecution(int executionTime) {
        if (executionTime < 1000) {
            return 40; // Ogni 40 iterazioni per executionTime < 1 secondo
        } else if (executionTime < 5000) {
            return 10; // Ogni 10 iterazioni per executionTime tra 1 e 5 secondi
        } else {
            return 1;  // Logga ogni iterazione per executionTime >= 5 secondi
        }
    }

    /**
     * * in questo caso si deve trovare lo start avendo il periodo ed il numero degli * elementi da prendere (a ritroso)
     */
    public Date computeStart(Date actualDate, Integer numberOfElement, TradingStrategy tradingStrategy) throws AssetServiceException {
        NormalizationRule normalizationRule = candleStickService.getNormalizationRule(
                Exchange.valueOf(tradingStrategy.getExchange()),
                Market.valueOf(tradingStrategy.getMarket()),
                tradingStrategy.getIntervalType());

        long multiplierByInterval = tradingStrategy.getIntervalType().milliseconds();
        long startTimeStamp = actualDate.getTime() - (multiplierByInterval * numberOfElement);
        long normalizedLong = IntervalUtils.normalizeLongByIntervalType(normalizationRule, startTimeStamp, tradingStrategy.getIntervalType());
        return DateUtils.convertToUtcDate(normalizedLong);

    }

    public Date buildEndDate(TradingStrategy tradingStrategy) {
        return tradingStrategy.getEndDate().compareTo(DateUtils.getUtcNow()) < 0
                ? tradingStrategy.getEndDate() : DateUtils.getUtcNow();
    }


    public List<SymbolDto> buildSymbolList(TradingStrategy tradingStrategy) throws SymbolNotFoundException, AssetServiceException {
        List<SymbolDto> symbolList = new ArrayList<>();

        String baseAsset = tradingStrategy.getBaseAsset();
        String quoteAsset = tradingStrategy.getQuoteAsset();
        String profitAndLossCurrency = tradingStrategy.getProfitAndLossCurrency();
        Exchange exchange = Exchange.valueOf(tradingStrategy.getExchange());
        Market market = Market.valueOf(tradingStrategy.getMarket());

        candleStickService.testSymbol(baseAsset, quoteAsset, exchange, market, tradingStrategy.getIntervalType());
        symbolList.add(SymbolDto.builder().baseAsset(baseAsset).quoteAsset(quoteAsset).build());

        if (!profitAndLossCurrency.equals(quoteAsset) && !profitAndLossCurrency.equals(baseAsset)) {
            symbolList.add(buildSymbolWithProfitCurrency(tradingStrategy, baseAsset, profitAndLossCurrency));
            symbolList.add(buildSymbolWithProfitCurrency(tradingStrategy, quoteAsset, profitAndLossCurrency));
        }

        return symbolList;
    }

    public List<SymbolDto> buildAllowableSymbolList(TradingStrategy tradingStrategy) {
        List<SymbolDto> possibleSymbolList = new ArrayList<>();

        String baseAsset = tradingStrategy.getBaseAsset();
        String quoteAsset = tradingStrategy.getQuoteAsset();
        String profitAndLossCurrency = tradingStrategy.getProfitAndLossCurrency();

        possibleSymbolList.add(
                SymbolDto.builder()
                        .baseAsset(baseAsset)
                        .quoteAsset(quoteAsset)
                        .build()
        );

        possibleSymbolList.add(
                SymbolDto.builder()
                        .baseAsset(baseAsset)
                        .quoteAsset(profitAndLossCurrency)
                        .build()
        );

        possibleSymbolList.add(
                SymbolDto.builder()
                        .baseAsset(quoteAsset)
                        .quoteAsset(profitAndLossCurrency)
                        .build()
        );

        possibleSymbolList.add(
                SymbolDto.builder()
                        .baseAsset(profitAndLossCurrency)
                        .quoteAsset(baseAsset)
                        .build()
        );

        possibleSymbolList.add(
                SymbolDto.builder()
                        .baseAsset(profitAndLossCurrency)
                        .quoteAsset(quoteAsset)
                        .build()
        );
        return possibleSymbolList;
    }

    public boolean containsAsset(List<SymbolDto> symbols, String asset) {
        return symbols.stream().anyMatch(s -> s.getQuoteAsset().equalsIgnoreCase(asset) || s.getBaseAsset().equalsIgnoreCase(asset));
    }


    private SymbolDto buildSymbolWithProfitCurrency(TradingStrategy tradingStrategy, String baseAsset, String profitAndLossCurrency) throws SymbolNotFoundException, AssetServiceException {
        boolean normalSide = true;
        Exchange exchange = Exchange.valueOf(tradingStrategy.getExchange());
        Market market = Market.valueOf(tradingStrategy.getMarket());
        try {
            candleStickService.testSymbol(baseAsset, profitAndLossCurrency, exchange, market, tradingStrategy.getIntervalType());
        } catch (SymbolNotFoundException e) {
            // before throw exception try for opposite couple
            normalSide = false;
            candleStickService.testSymbol(profitAndLossCurrency, baseAsset, exchange, market, tradingStrategy.getIntervalType());
        }
        return SymbolDto.builder()
                .baseAsset(normalSide ? baseAsset : profitAndLossCurrency)
                .quoteAsset(normalSide ? profitAndLossCurrency : baseAsset)
                .build();
    }

    public Date buildStartDate(TradingStrategy tradingStrategy) {
        if (tradingStrategy.getType().equals(TradingStrategy.Type.EMA_FAST_SLOW)) {
            return IntervalUtils.getBeforeTimeByInterval(tradingStrategy.getStartDate(), tradingStrategy.getIntervalType(), 100);
        } else {
            return tradingStrategy.getStartDate();
        }
    }
}
