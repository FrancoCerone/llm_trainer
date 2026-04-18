package com.cosmicdeflation.cryptogenerator.strategy.calculator;

import com.cosmicdeflation.cryptogenerator.dto.CandleStickDto;
import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.service.IterationService;
import com.cosmicdeflation.cryptogenerator.strategy.util.StrategyUtil;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.cosmicdeflation.stocktechnicals.indicators.RelativeStrengthIndex;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Component
public class RsiCalculatorImpl implements RsiCalculator {

    @Autowired
    CandleStickService candleStickService;
    @Autowired
    StrategyUtil strategyUtil;

    @Autowired
    IterationService iterationService;


    @Override
    public Decimal calculateRsi(List<Decimal> valueList, Integer interval) throws Exception {
        return calculateRsi(valueList.toArray(new Decimal[0]), interval);
    }

    @Override
    public Decimal calculateRsi(Decimal[] valueList, Integer interval) throws Exception {
        try {
            double[] doublesValues = Arrays.stream(valueList).mapToDouble(Decimal::doubleValue).toArray();
            RelativeStrengthIndex rsiCalculator = new RelativeStrengthIndex();
            double[] emaList = rsiCalculator.calculate(doublesValues, interval).getRSI();
            if (emaList.length > 0) {
                return new Decimal(emaList[emaList.length - 1]);
            } else {
                throw new RuntimeException("invalid parameter to calculate RSI!!!");
            }
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public Decimal[] calculateRsiValues(Decimal[] valueList, Integer interval) throws Exception {
        double[] doublesValues = Arrays.stream(valueList).mapToDouble(Decimal::doubleValue).toArray();
        RelativeStrengthIndex rsiCalculator = new RelativeStrengthIndex();
        double[] rsi = rsiCalculator.calculate(doublesValues, interval).getRSI();
        return Arrays.stream(rsi).mapToObj(Decimal::new).toArray(Decimal[]::new);
    }

    @Override
    public Decimal calculateRsiWithStrategy(TradingStrategy strategy, Date actualDate, Integer rsiPeriod) throws Exception {
        Date start = strategyUtil.computeStart(actualDate, rsiPeriod + 1, strategy);
        long multiplierByInterval = strategy.getIntervalType().milliseconds();
        Date end = DateUtils.convertToUtcDate(actualDate.getTime() + multiplierByInterval);

        String baseAsset = strategy.getBaseAsset();
        String quoteAsset = strategy.getQuoteAsset();
        Exchange exchange = Exchange.valueOf(strategy.getExchange());
        Market market = Market.valueOf(strategy.getMarket());
        IntervalType intervalType = IntervalType.valueOf(strategy.getIntervalType().name());

        List<CandleStickDto> assetList = candleStickService.getCandleSticks(start, end, baseAsset, quoteAsset, exchange, market, intervalType);

        List<Decimal> decimalValues = assetList.stream()
                .map(CandleStickDto::getClose)
                .toList();
        return calculateRsi(decimalValues, rsiPeriod);

    }

}
