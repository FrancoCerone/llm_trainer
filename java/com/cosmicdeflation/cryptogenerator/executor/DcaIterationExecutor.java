package com.cosmicdeflation.cryptogenerator.executor;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.service.DcaIterationCountService;
import com.cosmicdeflation.cryptogenerator.service.QuantityCalculationService;
import com.cosmicdeflation.cryptogenerator.specification.OrderFilterCriteria;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import com.cosmicdeflation.cryptogenerator.strategy.param.dca.DcaParams;
import com.cosmicdeflation.cryptogenerator.utils.CronUtil;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Log4j2
@Component
public class DcaIterationExecutor extends AbstractIterationExecutor {


    @Autowired
    CronUtil cronUtil;

    @Autowired
    QuantityCalculationService quantityCalculationService;

    @Autowired
    DcaIterationCountService dcaIterationCountService;


    @Override
    public StrategyType getStrategyType() {
        return StrategyType.DCA;
    }

    @Override
    public StrategyIteration doIteration(StrategyIteration actualIteration) throws IterationException, ParameterExtractorException, OrderException {
        TradingStrategy tradingStrategy = actualIteration.getTradingStrategy();

        Date timeOfIteration = actualIteration.getTimeOfIteration();
        Optional<String> cronExpressionOpt = parameterExtractor.extractParam(
                tradingStrategy.getParams(), DcaParams.CRON_EXPRESSION_PARAM_OR_NULL);
        if (cronUtil.isDateMatchingCron(cronExpressionOpt, timeOfIteration)
                && !orderAlreadyOpenInAcceptedCron(timeOfIteration, tradingStrategy, cronExpressionOpt)) {
            Optional<CandleStickDto> optionalCandleStick;
            try {
                optionalCandleStick = getCandleStick(timeOfIteration, tradingStrategy);
            } catch (AssetServiceException e) {
                throw new IterationException(timeOfIteration, "Can't retrieve candlestick data", e);
            }

            if (optionalCandleStick.isPresent()) {
                CandleStickDto candleStick = optionalCandleStick.get();
                boolean isConvenient = isConvenientToBuy(tradingStrategy, actualIteration, candleStick);
                if (isConvenient || isLastOpportunity(tradingStrategy, timeOfIteration)) {
                    //
                    log.debug("it' time to buy" + tradingStrategy.getId());
                    openOrder(tradingStrategy, candleStick);
                } else {
                    log.debug("Condizioni non soddisfatte per acquisto strategia " + tradingStrategy.getId());
                }
            } else {
                actualIteration.setStatus(StrategyIteration.IterationStatus.CANDLESTICK_MISSING);
            }

            if (actualIteration.getStatus().equals(StrategyIteration.IterationStatus.IN_ERROR)) {
                throw new IterationException(timeOfIteration, "Error during iteration: " + DateUtils.convertDateToString(timeOfIteration));
            }
        }

        return actualIteration;
    }


    @Override
    protected void onStrategyTerminated(TradingStrategy tradingStrategy, StrategyIteration strategyIteration) throws IterationException, OrderException {
        Optional<StrategyIteration> lastIterationOpt = iterationService.getLastIteration(tradingStrategy);
        if (lastIterationOpt.isPresent()) {
            StrategyIteration lastIteration = lastIterationOpt.get();
            Optional<CandleStickDto> optionalCandleStick = Optional.empty();
            try {
                optionalCandleStick = getCandleStick(lastIteration.getTimeOfIteration(), strategyIteration.getTradingStrategy());
            } catch (AssetServiceException e) {
                throw new IterationException(strategyIteration.getTimeOfIteration(), "Can't retrieve CandleStick with time: " + lastIteration.getTimeOfIteration() + "  for trading srategy : " + strategyIteration.getTradingStrategy());
            }
            if (optionalCandleStick.isPresent()) {
                closeAllOrders(tradingStrategy, optionalCandleStick);
            } else {
                throw new IterationException(strategyIteration.getTimeOfIteration(),
                        "Can't retrieve CandleStick with time:" + lastIteration.getTimeOfIteration() + "  for trading srategy : " + strategyIteration.getTradingStrategy());
            }
        }
    }

    private void closeAllOrders(TradingStrategy tradingStrategy, Optional<CandleStickDto> optionalCandleStick) throws IterationException, OrderException {
        CandleStickDto candleStickDto = optionalCandleStick.get();
        OrderFilterCriteria filterCriteria = OrderFilterCriteria.builder()
                .tradingStrategy(tradingStrategy)
                .side(Order.Side.BUY)
                .build();
        List<OrderDto> ordersToClose = orderService.findOrders(filterCriteria);

        Optional<Integer> leverParm;
        try {
            leverParm = parameterExtractor.extractParam(tradingStrategy.getParams(), DcaParams.LEVER_RATE_PARAM_OR_NULL);
        } catch (ParameterExtractorException e) {
            throw new IterationException(tradingStrategy.getEndDate(), e.getMessage(), e);
        }
        final Integer lever = leverParm.isPresent() ? leverParm.get().intValue() : 1;

        for (OrderDto o : ordersToClose) {
            // For SELL orders, we should use the executed quantity from the original BUY order
            // instead of recalculating from quote asset amount
            Decimal sellQuantity = o.getExecutedQuantity();

            CreateNewOrder orderRequest = CreateNewOrder.builder()
                    .exchange(Exchange.valueOf(tradingStrategy.getExchange()))
                    .baseAsset(tradingStrategy.getBaseAsset())
                    .quoteAsset(tradingStrategy.getQuoteAsset())
                    .orderSide(OrderSide.SELL)
                    .positionSide(o.getPositionSide())
                    .type(OrderType.MARKET)
                    .leverRate(lever.intValue())
                    .quantity(sellQuantity)
                    .price(candleStickDto.getClose())
                    .simulation(tradingStrategy.isSimulation())
                    .market(Market.valueOf(tradingStrategy.getMarket()))
                    .build();
            OrderDto closeOrder = orderService.createOrder(tradingStrategy, orderRequest);
            tradeService.closeTrade(o, closeOrder);
        }
    }

    /**
     * Checks if there is already an open order for the trading strategy within the cron window.
     * The method determines if a new order can be placed based on the time of the last order
     * and the cron expression window.
     *
     * @param timeOfIteration   The current time of iteration
     * @param tradingStrategy   The trading strategy to check
     * @param cronExpressionOpt Optional cron expression that defines the time window
     * @return true if there is an open order within the cron window, false otherwise
     */
    public boolean orderAlreadyOpenInAcceptedCron(Date timeOfIteration, TradingStrategy
            tradingStrategy, Optional<String> cronExpressionOpt) {
        Optional<OrderDto> lastOrder = orderService.getLastOrderByTradingStrategy(tradingStrategy);
        if (lastOrder.isEmpty()) {
            return false;
        }
        Date lastOrderTime = lastOrder.get().getTimeOfCreation();
        // caso in cui non c'e' la CRON allora risulta un ordine già aperta SSE = alla timeOfIteration
        if (cronExpressionOpt.isEmpty() && lastOrderTime.compareTo(timeOfIteration) == 0) {
            return true;
        }

        return cronUtil.isTimeInSameCronWindow(timeOfIteration, lastOrderTime, tradingStrategy, cronExpressionOpt);
    }


    private boolean isLastOpportunity(TradingStrategy tradingStrategy, Date timeOfIteration) throws
            ParameterExtractorException {
        Date nextTimeIteratinTime = IntervalUtils.addTime(timeOfIteration, tradingStrategy.getIntervalType());
        Optional<String> cronExpressionOpt = parameterExtractor.extractParam(
                tradingStrategy.getParams(), DcaParams.CRON_EXPRESSION_PARAM_OR_NULL);
        return !cronUtil.isDateMatchingCron(cronExpressionOpt, nextTimeIteratinTime);
    }

    private OrderDto openOrder(TradingStrategy tradingStrategy, CandleStickDto candleStick) throws ParameterExtractorException, OrderException {

        PositionSide positionSide = null;
        Optional<String> positionSideParamStringOpt = parameterExtractor.extractParam(tradingStrategy.getParams(), DcaParams.POSITION_SIDE_PARAM_OR_NULL);
        if (positionSideParamStringOpt.isPresent()) {
            positionSide = PositionSide.valueOf(positionSideParamStringOpt.get());
        }


        Optional<Integer> leverParm = parameterExtractor.extractParam(tradingStrategy.getParams(), DcaParams.LEVER_RATE_PARAM_OR_NULL);
        Integer lever = 1;
        if (leverParm.isPresent()) {
            lever = leverParm.get().intValue();
        }

        // Calculate quantity per order based on total iterations
        Decimal quantityPerOrder = calculateQuantityPerOrder(tradingStrategy, candleStick);

        CreateNewOrder orderRequest = CreateNewOrder.builder()
                .exchange(Exchange.valueOf(tradingStrategy.getExchange()))
                .baseAsset(tradingStrategy.getBaseAsset())
                .quoteAsset(tradingStrategy.getQuoteAsset())
                .orderSide(OrderSide.BUY)
                .positionSide(positionSide)
                .type(OrderType.MARKET)
                .leverRate(lever)
                .quantity(quantityPerOrder)
                .price(candleStick.getClose())
                .simulation(tradingStrategy.isSimulation())
                .market(Market.valueOf(tradingStrategy.getMarket()))
                .build();

        OrderDto order = orderService.createOrder(tradingStrategy, orderRequest);
        tradeService.openTrade(order);
        return order;

    }

    /**
     * Calculates the quantity per order by dividing the total quote asset amount
     * by the total number of possible iterations.
     *
     * @param tradingStrategy The trading strategy
     * @param candleStick     The current candlestick data
     * @return The quantity per order in base asset
     * @throws ParameterExtractorException if there's an error extracting parameters
     */
    private Decimal calculateQuantityPerOrder(TradingStrategy tradingStrategy, CandleStickDto candleStick) throws ParameterExtractorException {
        // Get total number of possible iterations
        int totalIterations = dcaIterationCountService.calculateTotalIterations(tradingStrategy);

        if (totalIterations == 0) {
            log.warn("No iterations found for strategy {}, using full quote asset amount", tradingStrategy.getId());
            return quantityCalculationService.calculateBaseAssetQuantity(tradingStrategy, candleStick);
        }

        // Calculate quote asset amount per order
        Decimal quoteAssetAmount = tradingStrategy.getQuoteAssetAmount();
        Decimal quoteAssetPerOrder = quoteAssetAmount.divide(Decimal.valueOf(totalIterations));

        log.debug("Strategy {}: Total iterations: {}, Quote asset amount: {}, Quote asset per order: {}",
                tradingStrategy.getId(), totalIterations, quoteAssetAmount, quoteAssetPerOrder);

        // Convert quote asset amount to base asset quantity using current price
        Decimal baseAssetQuantity = quoteAssetPerOrder.divide(candleStick.getClose());

        log.debug("Base asset quantity per order: {} for strategy {}", baseAssetQuantity, tradingStrategy.getId());

        return baseAssetQuantity;
    }


    private boolean isConvenientToBuy(TradingStrategy strategy, StrategyIteration iteration, CandleStickDto candle) throws
            ParameterExtractorException, IterationException {
        Optional<String> policyParam = parameterExtractor.extractParam(strategy.getParams(), DcaParams.CONVENIENCE_POLICY);

        if (policyParam.isEmpty()) return true;

        Optional<DcaParams.ConveniencePolicy> policyOpt = DcaParams.ConveniencePolicy.fromString(policyParam.get());
        if (policyOpt.isEmpty()) {
            log.warn("Convenience policy not recognized: " + policyParam.get());
            return false;
        }

//        DcaParams.ConveniencePolicy policy = policyOpt.get();
//        Date date = iteration.getTimeOfIteration();
//
//        return switch (policy) {
//            case BELOW_EMA -> {
//                Decimal ema;
//                try {
//                    int emaPeriod = 30;
//                    ema = emaCalculator.calculateEmaWithStrategy(strategy, emaPeriod, iteration.getTimeOfIteration());
//                } catch (Exception e) {
//                    throw new IterationException("Can't calculate EMA, for iteration date: " + iteration.getTimeOfIteration() + " for error:" + e.getMessage(), e);
//                }
//                yield candle.getClose().compareTo(ema) < 0;
//            }
//            case RSI_OVERSOLD -> {
//                Decimal rsi;
//                int rsiDownTreshold = 30;
//                try {
//                    int rsiPeriod = 14;
//                    rsi = rsiCalculator.calculateRsiWithStrategy(strategy, iteration.getTimeOfIteration(), rsiPeriod);
//                } catch (Exception e) {
//                    throw new IterationException("Can't calculate RSI, for iteration date: " + iteration.getTimeOfIteration() + " for error:" + e.getMessage(), e);
//                }
//                yield rsi.compareTo(new Decimal(rsiDownTreshold)) < 0;
//            }
//            case MOMENTUM_DROP -> {
//                Decimal price7daysAgo = candleStickService.getAssetsPage()getCloseAt(strategy.getAsset(), date.minusDays(7));
//                BigDecimal threshold = price7daysAgo.multiply(new BigDecimal("0.95"));
//                yield candle.getClose().compareTo(threshold) < 0;
//            }
//            case MINIMUM_LAST_N_DAYS -> {
//                BigDecimal min = candleService.getMinCloseInRange(strategy.getAsset(), date.minusDays(10), date);
//                yield candle.getClose().compareTo(min) <= 0;
//            }
//        };
        return false;
    }


}
