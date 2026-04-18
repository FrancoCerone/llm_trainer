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
import com.cosmicdeflation.stocktechnicals.indicators.ExponentialMovingAverage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Component
public class EmaCalculatorImpl implements EmaCalculator {

    @Autowired
    CandleStickService candleStickService;

    @Autowired
    IterationService iterationService;

    @Autowired
    StrategyUtil strategyUtil;

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Decimal[] calculateValues(Decimal[] valueList, Integer period) throws Exception {
        validateValues(valueList); // Lancia eccezione
        ExponentialMovingAverage exponentialMovingAverage = new ExponentialMovingAverage();
        double[] doublevalues = Arrays.stream(valueList).mapToDouble(Decimal::doubleValue).toArray();
        double[] doubleReturn = exponentialMovingAverage.calculate(doublevalues, period).getEMA();
        return Arrays.stream(doubleReturn).mapToObj(Decimal::new).toArray(Decimal[]::new);
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Decimal calculateValue(Decimal[] valueList, Integer period) throws Exception {
        validateValues(valueList); // Lancia eccezione
        ExponentialMovingAverage exponentialMovingAverage = new ExponentialMovingAverage();
        double[] doublevalues = Arrays.stream(valueList).mapToDouble(Decimal::doubleValue).toArray();
        double[] emaArray = exponentialMovingAverage.calculate(doublevalues, period).getEMA();
        if (emaArray.length == 0) {
            throw new IllegalArgumentException("The Ema array is empty please check it!!");
        }
        double v = emaArray[emaArray.length - 1];
        return new Decimal(v);
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Decimal calculateWithPrecEma(Decimal precEma, Decimal price, int period) {
        ExponentialMovingAverage exponentialMovingAverage = new ExponentialMovingAverage();
        double emaValue = exponentialMovingAverage.getEmaValue(precEma.doubleValue(), price.doubleValue(), period);
        return new Decimal(emaValue);
    }

    @Override
    public Decimal calculateEmaWithStrategy(TradingStrategy strategy, Integer emaPeriod,
                                            Date actualDate) throws Exception {
        // if is the first iteration we need of 20+1 closing price
        Date start = strategyUtil.computeStart(actualDate, emaPeriod, strategy);
        long multiplierByInterval = strategy.getIntervalType().milliseconds();
        Date end = DateUtils.convertToUtcDate(actualDate.getTime() + multiplierByInterval);
        String baseAsset = strategy.getBaseAsset();
        String quoteAsset = strategy.getQuoteAsset();
        Exchange exchange = Exchange.valueOf(strategy.getExchange());
        IntervalType intervalType = IntervalType.valueOf(strategy.getIntervalType().name());

        List<CandleStickDto> assetList = candleStickService.getCandleSticks(start, end, baseAsset,
                quoteAsset, exchange, Market.valueOf(strategy.getMarket()), intervalType);
        List<Decimal> decimalValues = assetList.stream().map(CandleStickDto::getClose)
                .toList();

        return calculateValue(decimalValues.toArray(new Decimal[0]), emaPeriod);
    }

    private static void validateValues(Decimal[] valueList) throws EmaCalculatorException {
        // Controllo se esiste almeno un valore null
        boolean hasNull = Arrays.stream(valueList)
                .anyMatch(v -> v == null);

        // Lancia l'eccezione se c'è almeno un elemento null
        if (hasNull) {
            // Concatena gli elementi della lista (inclusi quelli null) per il messaggio
            String listString = Arrays.toString(valueList);
            throw new EmaCalculatorException("Can't calculate ema because in this list " + listString + " some element are null");
        }
    }
}
