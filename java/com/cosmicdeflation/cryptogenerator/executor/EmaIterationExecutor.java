package com.cosmicdeflation.cryptogenerator.executor;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIterationLog;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.TrendType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.GradientCalculatorException;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.strategy.calculator.EmaCalculator;
import com.cosmicdeflation.cryptogenerator.strategy.calculator.GradientCalculator;
import com.cosmicdeflation.cryptogenerator.strategy.calculator.RsiCalculator;
import com.cosmicdeflation.cryptogenerator.strategy.ema.*;
import com.cosmicdeflation.cryptogenerator.strategy.ema.condition.ConditionTimeUtil;
import com.cosmicdeflation.cryptogenerator.strategy.ema.enums.CrossEventType;
import com.cosmicdeflation.cryptogenerator.strategy.ema.enums.RsiEventType;
import com.cosmicdeflation.cryptogenerator.strategy.ema.position.EmaPositionService;
import com.cosmicdeflation.cryptogenerator.strategy.ema.position.OpeningEmaPositionParamsDto;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.cosmicdeflation.cryptogenerator.utils.PercentageCalculatorWithReductionFactor;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static com.cosmicdeflation.cryptogenerator.strategy.param.ema.EmaStrategyParams.*;


@Log4j2
@Component
public class EmaIterationExecutor extends AbstractIterationExecutor {

    public static final String RSI_EVENT = "RSI_EVENT";
    public static final String CROSS_EVENT = "CROSS_EVENT";

//    public static final String CLOSING_PRICE = "CLOSING_PRICE";
//    public static final String FAST_EMA_GRADIENT = "FAST_EMA_GRADIENT";


    public static final String EVENT_TYPE = "EventType";
    public static final String SLOW_EMA = "SlowEma";
    public static final String FAST_EMA = "FastEma";

    public static final String TAKE_PROFIT_STOP_LOSS_REDUCED_EVENT = "TAKE_PROFIT_STOP_LOSS_REDUCED_EVENT";

    public static final String REDUCED_TAKE_PROFIT_PERCENTAGE = "reducedTakeProfitPercentage";

    public static final String REDUCED_STOP_LOSS_PERCENTAGE = "reducedStopLossPercentage";


    public static final String REDUCED_TAKE_PROFIT_VALUE = "reducedTakeProfitValue";

    public static final String REDUCED_STOP_LOSS_VALUE = "reducedStopLossValue";

    public static final String RSI = "rsi";

    @Autowired
    private EmaConditionService emaConditionService;

    @Autowired
    private EmaLoggingService emaLoggingService;


    @Autowired
    protected GradientCalculator gradientCalculator;


    @Autowired
    private EmaCalculator emaCalculator;

    @Autowired
    private RsiCalculator rsiCalculator;

    @Autowired
    PercentageCalculatorWithReductionFactor percentageCalculatorWithReductionFactor;
    @Autowired
    private EmaPositionService emaPositionService;


    @Override
    public StrategyType getStrategyType() {
        return StrategyType.EMA_FAST_SLOW;
    }

    @Override
    public StrategyIteration doIteration(StrategyIteration actualIteration) throws IterationException, ParameterExtractorException, OrderException {
        TradingStrategy tradingStrategy = actualIteration.getTradingStrategy();
        log.debug("Starting executor of strategy : " + tradingStrategy.getId());

        actualIteration = initStrategyIteration(actualIteration);
        final AtomicReference<IterationException> referenceException = new AtomicReference<>();
        Optional<CandleStickDto> optionalCandleStick;
        try {
            optionalCandleStick = getCandleStick(actualIteration.getTimeOfIteration(), tradingStrategy);
        } catch (AssetServiceException e) {
            throw new IterationException(actualIteration.getTimeOfIteration(), e.getMessage(), e);
        }
        if (optionalCandleStick.isPresent()) {
            createIteration(tradingStrategy, actualIteration, referenceException, optionalCandleStick.get());
        } else {
            emaLoggingService.addLogForCandleStickNotFound(actualIteration);
        }

        if (referenceException.get() != null) {
            emaLoggingService.addStrategyErrorLog(actualIteration, referenceException.get());
        }
        if (actualIteration.getStatus().equals(StrategyIteration.IterationStatus.IN_ERROR)) {
            throw new IterationException(actualIteration.getTimeOfIteration(),
                    "Error during iteration :" + DateUtils.convertDateToString(actualIteration.getTimeOfIteration()));
        }
        return actualIteration;
    }


    @Override
    protected void onStrategyTerminated(TradingStrategy tradingStrategy, StrategyIteration strategyIteration) throws IterationException, OrderException {
        Optional<StrategyIteration> lastIterationOpt = iterationService.getLastIterationDone(tradingStrategy);
        if (lastIterationOpt.isPresent()) {

            StrategyIteration lastIteration = lastIterationOpt.get();
            IterationAdditionalData iterationAdditionalData;
            try {
                iterationAdditionalData = IterationAdditionalData.deserialize(lastIteration);
            } catch (JsonProcessingException e) {
                throw new IterationException(strategyIteration.getTimeOfIteration(),
                        "Error during deserializing IterationAdditionalData! of last iteration: " + lastIteration.toString());
            }
            StrategyAdditionalData strategyAdditionalData = iterationAdditionalData.getStrategyAdditionalData();
            Optional<CandleStickDto> optionalCandleStick = Optional.empty();
            try {
                optionalCandleStick = getCandleStick(strategyIteration.getTimeOfIteration(), strategyIteration.getTradingStrategy());
            } catch (AssetServiceException e) {
                throw new IterationException(strategyIteration.getTimeOfIteration(), "Cant retrieve CandleStick with time: " + lastIteration.getTimeOfIteration() + "  for trading srategy : " + strategyIteration.getTradingStrategy());
            }
            if (optionalCandleStick.isPresent()) {
                emaPositionService.closePosition(strategyIteration.getTradingStrategy(), "CLOSE_FOR_END_TIME", strategyAdditionalData, strategyIteration, optionalCandleStick.get());
            } else {
                throw new IterationException(strategyIteration.getTimeOfIteration(),
                        "Can't retrieve CandleStick with time:" + lastIteration.getTimeOfIteration() + "  for trading srategy : " + strategyIteration.getTradingStrategy());
            }
        }
    }

    private void createIteration(TradingStrategy tradingStrategy, StrategyIteration actualIteration,
                                 AtomicReference<IterationException> referenceException, CandleStickDto candleStick) throws IterationException, ParameterExtractorException, OrderException {
        Date actualDate = actualIteration.getTimeOfIteration();

        Decimal fastEma = calculateFastEma(actualIteration, tradingStrategy, actualDate);
        Decimal slowEma = calculateSlowEma(actualIteration, tradingStrategy, actualDate);
        Decimal actualRsi = calculateRsi(actualIteration, tradingStrategy, actualDate);

        Optional<StrategyIteration> optLastIterationDone = iterationService.getLastIterationDone(tradingStrategy);

        Decimal closePrice = candleStick.getClose();
        IterationAdditionalData iterationData = createAdditionalDataIteration(slowEma, fastEma, actualRsi, closePrice);

        StrategyAdditionalData strategyData = getOrCreateStrategyData(optLastIterationDone);

        try {
            calculateAndSetFastEmaGradient(fastEma, iterationData, optLastIterationDone);

            // Manage Cross Event
            manageCrossEvent(actualIteration, fastEma, slowEma, iterationData, strategyData);

            // Manage Gradient Event:
            manageRsiEvent(tradingStrategy, actualIteration, actualRsi, iterationData, strategyData);

            // Populate OrderLog on iterationData
            Optional<OrderDto> optionalOpenOrder = emaPositionService.getOpenOrder(strategyData);
            if (optionalOpenOrder.isPresent()) {

                OrderDto orderDto = optionalOpenOrder.get();


                Decimal reductionFactorForTakeProfit = parameterExtractor.extractParam(
                        tradingStrategy.getParams(), REDUCTION_FACTOR_FOR_TAKE_PROFIT_FOR_EACH_CROSS).get();

                Decimal reductionFactorForStopLoss = parameterExtractor.extractParam(
                        tradingStrategy.getParams(), REDUCTION_FACTOR_FOR_STOP_LOSS_FOR_EACH_CROSS).get();

                List<StrategyEvent> crossEventList = getCrossEventList(strategyData);
                Date timeOfOrderCreation = orderDto.getTimeOfCreation();
                int numberOfCrossFromOpenOrder = StrategyEvent.countEventsAfterDate(crossEventList,
                        timeOfOrderCreation);
                Decimal takeProfitOnOperation;
                Decimal stopLossOnOperation;
                if (orderDto.getPositionSide().equals(PositionSide.LONG)) {
                    takeProfitOnOperation = parameterExtractor.extractParam(tradingStrategy.getParams(),
                            TAKE_PROFIT_ON_OPERATION_LONG).orElseThrow(() -> new IterationException(actualDate, TAKE_PROFIT_ON_OPERATION_LONG + " not found!"));
                    stopLossOnOperation = parameterExtractor.extractParam(tradingStrategy.getParams(),
                            STOP_LOSS_ON_OPERATION_LONG).orElseThrow(() -> new IterationException(actualDate, STOP_LOSS_ON_OPERATION_LONG + " not found!"));
                } else {
                    takeProfitOnOperation = parameterExtractor.extractParam(tradingStrategy.getParams(),
                            TAKE_PROFIT_ON_OPERATION_SHORT).orElseThrow(() -> new IterationException(actualDate, TAKE_PROFIT_ON_OPERATION_SHORT + " not found!"));
                    stopLossOnOperation = parameterExtractor.extractParam(tradingStrategy.getParams(),
                            STOP_LOSS_ON_OPERATION_SHORT).orElseThrow(() -> new IterationException(actualDate, STOP_LOSS_ON_OPERATION_SHORT + " not found!"));
                }

                Decimal reducedTakeProfitPercentage = percentageCalculatorWithReductionFactor.calculatePercentage(
                        numberOfCrossFromOpenOrder, takeProfitOnOperation, reductionFactorForTakeProfit);


                Decimal reducedStopLossPercentage = percentageCalculatorWithReductionFactor.calculatePercentage(
                        numberOfCrossFromOpenOrder, stopLossOnOperation, reductionFactorForStopLoss);

                StrategyEvent strategyEvent = new StrategyEvent();
                strategyEvent.putValue(REDUCED_TAKE_PROFIT_PERCENTAGE, reducedTakeProfitPercentage);
                strategyEvent.putValue(REDUCED_STOP_LOSS_PERCENTAGE, reducedStopLossPercentage);
                if (orderDto.getPositionSide().equals(PositionSide.SHORT)) {
                    strategyEvent.putValue(REDUCED_TAKE_PROFIT_VALUE, orderDto.getPrice().subtract(orderDto.getPrice().multiply(reducedTakeProfitPercentage).divide(new Decimal(100D))).doubleValue());
                    strategyEvent.putValue(REDUCED_STOP_LOSS_VALUE, orderDto.getPrice().add(orderDto.getPrice().multiply(reducedStopLossPercentage).divide(new Decimal(100D))).doubleValue());
                } else {
                    strategyEvent.putValue(REDUCED_TAKE_PROFIT_VALUE, orderDto.getPrice().add(orderDto.getPrice().multiply(reducedTakeProfitPercentage).divide(new Decimal(100D))).doubleValue());
                    strategyEvent.putValue(REDUCED_STOP_LOSS_VALUE, orderDto.getPrice().subtract(orderDto.getPrice().multiply(reducedStopLossPercentage).divide(new Decimal(100D))).doubleValue());
                }

                iterationData.getStrategyEvents().put(TAKE_PROFIT_STOP_LOSS_REDUCED_EVENT, strategyEvent);

            }

            // close position if NECESSARY
            closePositionIfNecessary(tradingStrategy, actualIteration, candleStick, iterationData, strategyData);
            // open position if is NECESSARY
            openPositionIfIsNecessary(tradingStrategy, actualIteration, strategyData, iterationData, closePrice);


            iterationData.setStrategyAdditionalData(strategyData);
            actualIteration.getStrategyIterationLogList().get(0)
                    .setAdditionalData(IterationAdditionalData.serialize(iterationData));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            referenceException.set(new IterationException(actualDate, e.getMessage()));
        }
    }


    private void openPositionIfIsNecessary(TradingStrategy tradingStrategy, StrategyIteration actualIteration, StrategyAdditionalData strategyData, IterationAdditionalData iterationData, Decimal closePrice) throws IterationException, ParameterExtractorException, OrderException {
        if (!emaPositionService.thereIsOpenOrder(strategyData)) {
            if (canOpenShortPosition(strategyData, iterationData, actualIteration, tradingStrategy)) {
                emaPositionService.openPosition(tradingStrategy, strategyData, actualIteration, iterationData, closePrice, PositionSide.SHORT);
            } else if (canOpenLongPosition(strategyData, iterationData, actualIteration, tradingStrategy)) {
                emaPositionService.openPosition(tradingStrategy, strategyData, actualIteration, iterationData, closePrice, PositionSide.LONG);
            }
        }
    }

    private void manageRsiEvent(TradingStrategy tradingStrategy, StrategyIteration iteration, Decimal actualRsi, IterationAdditionalData iterationData, StrategyAdditionalData strategyData) throws IterationException, ParameterExtractorException {
        // Manage Rsi Event
        boolean rsiEventOccurred = rsiEventHasOccured(iteration, actualRsi, tradingStrategy);
        if (rsiEventOccurred) {
            // lo imposto nella strategyData e iterationData
            populateRsiEventOnAdditionalData(iteration, actualRsi, strategyData, iterationData,
                    tradingStrategy);
        }
    }

    private void calculateAndSetFastEmaGradient(Decimal fastEma,
                                                IterationAdditionalData iterationData,
                                                Optional<StrategyIteration> optLastIterationDone) throws IterationException {

        Optional<Decimal> optGradient = calculateGradient(fastEma, optLastIterationDone);
        iterationData.setFastEmaGradient(optGradient.isPresent() ? optGradient.get().doubleValue() : null);
    }

    private void manageCrossEvent(StrategyIteration iteration, Decimal fastEma, Decimal slowEma, IterationAdditionalData iterationData, StrategyAdditionalData strategyData)
            throws IterationException {
        TrendType lastTrendType = strategyData.getTrendType();

        TrendType actualTrendType = calculateTrendByEmaFastSlow(iteration, slowEma, fastEma);
        strategyData.setTrendType(actualTrendType);

        boolean crossOccurred = lastTrendType != null && !lastTrendType.equals(actualTrendType);
        if (crossOccurred) {
            populateCrossEventOnAdditionalData(iteration, slowEma, fastEma, strategyData, actualTrendType, iterationData);
        }
    }

    private StrategyAdditionalData getOrCreateStrategyData(
            Optional<StrategyIteration> optLastIteration) throws IterationException {
        if (optLastIteration.isPresent()) {
            StrategyIteration strategyIteration = optLastIteration.get();
            IterationAdditionalData deserialize;
            try {
                deserialize = IterationAdditionalData.deserialize(strategyIteration);
            } catch (JsonProcessingException e) {
                throw new IterationException(strategyIteration.getTimeOfIteration(),
                        "Error during deserializing IterationAdditionalData! of last iteration: " + strategyIteration);
            }
            return deserialize.getStrategyAdditionalData() != null ? deserialize.getStrategyAdditionalData() : new StrategyAdditionalData();
        } else {
            return new StrategyAdditionalData();
        }
    }


    private void closePositionIfNecessary(TradingStrategy tradingStrategy, StrategyIteration iteration, CandleStickDto candleStick,
                                          IterationAdditionalData iterationData, StrategyAdditionalData strategyData)
            throws ParameterExtractorException, IterationException, OrderException {
        Optional<OrderDto> optionalOpenOrder = emaConditionService.getOpenOrder(strategyData);
        if (optionalOpenOrder.isPresent()) {
            OrderDto openOrder = optionalOpenOrder.get();
            Optional<Boolean> smartCloseEnabledOpt = openOrder.getPositionSide().equals(PositionSide.LONG) ?
                    parameterExtractor.extractParam(tradingStrategy.getParams(), SMART_CLOSE_ON_LONG_OR_NULL) :
                    parameterExtractor.extractParam(tradingStrategy.getParams(), SMART_CLOSE_ON_SHORT_OR_NULL);

            boolean isTakeProfitReached = emaConditionService.profitIsGreaterThanPercentage(optionalOpenOrder, iterationData, iteration);

            if (isTakeProfitReached) {
                if (smartCloseEnabledOpt.orElse(false)) {
                    boolean isTrendGoingDown = canOpenShortPosition(strategyData, iterationData, iteration, tradingStrategy);
                    if (isTrendGoingDown) {
                        emaPositionService.closePosition(tradingStrategy, "CLOSE_FOR_PROFIT_ON_SMART", strategyData, iteration, candleStick);
                        return;
                    }
                } else {
                    // Smart close non attivo, chiudiamo comunque per take profit raggiunto
                    emaPositionService.closePosition(tradingStrategy, "CLOSE_FOR_PROFIT", strategyData, iteration, candleStick);
                    return;
                }
            }
            boolean isLossReached = emaConditionService.lossIsGreaterThanPercentage(strategyData, iterationData, iteration);

            // Se non è stato raggiunto il lo stop loss, controlliamo eventuale chiusura per perdita
            if (isLossReached) {
                emaPositionService.closePosition(tradingStrategy, "CLOSE_FOR_LOSS", strategyData, iteration, candleStick);
            }
        }

    }


    private void populateCrossEventOnAdditionalData(StrategyIteration iteration, Decimal slowEma,
                                                    Decimal fastEma, StrategyAdditionalData strategyAdditionalData, TrendType trendType,
                                                    IterationAdditionalData iterationAdditionalData) {
        CrossEventType eventType =
                trendType.equals(TrendType.DOWN_TREND) ? CrossEventType.FAST_GO_DOWN_SLOW
                        : CrossEventType.FAST_GO_UP_SLOW;
        StrategyEvent crossEvent = new StrategyEvent();

        crossEvent.setTimeOfEvent(iteration.getTimeOfIteration());
        crossEvent.putValue(EVENT_TYPE, eventType.name());
        crossEvent.putValue(SLOW_EMA, slowEma.doubleValue());
        crossEvent.putValue(FAST_EMA, fastEma.doubleValue());
        crossEvent.setClosingPrice(iterationAdditionalData.getClosingPrice());
        List<StrategyEvent> crossEventList = getCrossEventList(strategyAdditionalData);
        if (crossEventList != null) {
            crossEventList.add(crossEvent);
            iterationAdditionalData.getStrategyEvents().put(CROSS_EVENT, crossEvent);
        }

    }

    private List<StrategyEvent> getCrossEventList(StrategyAdditionalData strategyAdditionalData) {
        return strategyAdditionalData.eventListByName(CROSS_EVENT);
    }

    private boolean rsiEventHasOccured(StrategyIteration iteration, Decimal rsi, TradingStrategy tradingStrategy) throws IterationException, ParameterExtractorException {
        return retriveRsiEventType(iteration, rsi, tradingStrategy) != null;
    }


    private void populateRsiEventOnAdditionalData(StrategyIteration iteration, Decimal rsi,
                                                  StrategyAdditionalData strategyAdditionalData,
                                                  IterationAdditionalData iterationAdditionalData, TradingStrategy tradingStrategy) throws IterationException, ParameterExtractorException {
        RsiEventType eventType = retriveRsiEventType(iteration, rsi, tradingStrategy);
        Optional<StrategyEvent> lastRsiEventOpt = strategyAdditionalData.findLastEventByName(RSI_EVENT);
        StrategyEvent updatedRsiEvent = createOrUpdateRsiEvent(eventType, rsi, lastRsiEventOpt,
                iteration, tradingStrategy);
        updatedRsiEvent.setClosingPrice(iterationAdditionalData.getClosingPrice());
        strategyAdditionalData.setStrategyEventByName(RSI_EVENT, updatedRsiEvent);
        iterationAdditionalData.getStrategyEvents().put(RSI_EVENT, updatedRsiEvent);
    }


    private RsiEventType retriveRsiEventType(StrategyIteration iteration, Decimal rsi, TradingStrategy emaStrategyData) throws IterationException, ParameterExtractorException {
        Integer rsiHeightThreshold = parameterExtractor.extractParam(emaStrategyData.getParams(),
                RSI_HEIGHT_THRESHOLD).orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), RSI_HEIGHT_THRESHOLD + " not found!"));
        if (rsi.greaterOrEqualTo(new Decimal(rsiHeightThreshold))) {
            return RsiEventType.OVER_BOUGHT;
        } else {
            Integer rsiDownThreshold = parameterExtractor.extractParam(emaStrategyData.getParams(),
                    RSI_DOWN_THRESHOLD).orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), RSI_DOWN_THRESHOLD + " not found!"));
            if (rsi.lessThan(new Decimal(rsiDownThreshold))) {
                return RsiEventType.OVER_SOLD;
            }
        }
        return null;
    }

    private StrategyEvent createOrUpdateRsiEvent(RsiEventType eventType, Decimal rsi,
                                                 Optional<StrategyEvent> lastRsiEventOpt, StrategyIteration iteration,
                                                 TradingStrategy tradingStrategy) {
        StrategyEvent newORUpdatedRsi;

        if (lastRsiEventOpt.isEmpty() || rsiEventIsOld(lastRsiEventOpt.get().getTimeOfEvent(), iteration, tradingStrategy)) {
            StrategyEvent rsiEvent = new StrategyEvent();
            rsiEvent.putValue(EVENT_TYPE, eventType.name());
            rsiEvent.setTimeOfEvent(iteration.getTimeOfIteration());
            rsiEvent.putValue(RSI, rsi);
            newORUpdatedRsi = rsiEvent;
        } else {
            StrategyEvent strategyEvent = lastRsiEventOpt.get();
            strategyEvent.putValue(RSI, rsi);
            strategyEvent.putValue(EVENT_TYPE, eventType.name());
            strategyEvent.setTimeOfEvent(iteration.getTimeOfIteration());
            newORUpdatedRsi = strategyEvent;
        }
        return newORUpdatedRsi;
    }

    private boolean rsiEventIsOld(Date timeOfEvent, StrategyIteration iteration,
                                  TradingStrategy tradingStrategy) {
        return !ConditionTimeUtil.isEventOccurredInIterations(iteration.getTimeOfIteration(), timeOfEvent, 1,
                tradingStrategy);
    }

    private boolean canOpenShortPosition(StrategyAdditionalData strategyData,
                                         IterationAdditionalData iterationData,
                                         StrategyIteration iteration,
                                         TradingStrategy tradingStrategy) throws IterationException, ParameterExtractorException {

        OpeningEmaPositionParamsDto params = extractPositionOpeningParamsForShort(iteration, tradingStrategy);
        return emaPositionService.canOpenPosition(strategyData, iterationData, iteration.getTimeOfIteration(), tradingStrategy, params);
    }

    private boolean canOpenLongPosition(StrategyAdditionalData strategyData,
                                        IterationAdditionalData iterationData,
                                        StrategyIteration iteration,
                                        TradingStrategy tradingStrategy) throws IterationException, ParameterExtractorException {

        OpeningEmaPositionParamsDto params = extractPositionOpeningParamsForLong(iteration, tradingStrategy);
        return emaPositionService.canOpenPosition(strategyData, iterationData, iteration.getTimeOfIteration(), tradingStrategy, params);
    }

    private OpeningEmaPositionParamsDto extractPositionOpeningParamsForLong(StrategyIteration iteration, TradingStrategy tradingStrategy) throws IterationException, ParameterExtractorException {
        Optional<Decimal> minimumFastEmaGradient = parameterExtractor.extractParam(tradingStrategy.getParams(), MINIMUM_POSITIVE_GRADIENT_ON_FAST_EMA_TO_OPEN_LONG_OR_NULL);
        Optional<String> crossTypeToOpenPosition = parameterExtractor.extractParam(tradingStrategy.getParams(), CROSS_TYPE_TO_OPEN_LONG_OR_NULL);
        Integer maxIterationNumber = parameterExtractor.extractParam(tradingStrategy.getParams(), MAX_ITERATIONS_WITHIN_CROSS_OCCURRED_TO_OPEN_LONG).orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), MAX_ITERATIONS_WITHIN_CROSS_OCCURRED_TO_OPEN_LONG + " not found!"));
        Optional<Decimal> differenceInPercentage = parameterExtractor.extractParam(tradingStrategy.getParams(), MINIMUM_EMA_DIFFERENCE_IN_PERCENTAGE_TO_OPEN_LONG_OR_NULL);
        Optional<String> rsiEventToOpen = parameterExtractor.extractParam(tradingStrategy.getParams(), RSI_EVENT_TO_OPEN_LONG_OR_NULL);
        Integer maxIterationSinceRsi = parameterExtractor.extractParam(tradingStrategy.getParams(), MAX_ITERATIONS_WITHIN_RSI_OCCURRED_TO_OPEN_LONG).orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), MAX_ITERATIONS_WITHIN_RSI_OCCURRED_TO_OPEN_LONG + " not found!"));
        return new OpeningEmaPositionParamsDto(minimumFastEmaGradient, crossTypeToOpenPosition, maxIterationNumber, differenceInPercentage, rsiEventToOpen, maxIterationSinceRsi, Order.PositionSide.LONG);
    }


    private OpeningEmaPositionParamsDto extractPositionOpeningParamsForShort(StrategyIteration iteration, TradingStrategy tradingStrategy) throws IterationException, ParameterExtractorException {
        Optional<Decimal> minimumFastEmaGradientforShort = parameterExtractor.extractParam(tradingStrategy.getParams(), MINIMUM_NEGATIVE_GRADIENT_ON_FAST_EMA_TO_OPEN_SHORT_OR_NULL);
        Optional<String> crossTypeToOpenPosition = parameterExtractor.extractParam(tradingStrategy.getParams(), CROSS_TYPE_TO_OPEN_SHORT_OR_NULL);
        Integer maxIterationsWithinCrossOccurredToOpen = parameterExtractor.extractParam(tradingStrategy.getParams(), MAX_ITERATIONS_WITHIN_CROSS_OCCURRED_TO_OPEN_SHORT).orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), MAX_ITERATIONS_WITHIN_CROSS_OCCURRED_TO_OPEN_SHORT + " not found!"));
        Optional<Decimal> minimumEmaDifferenceInPercentageToOpen = parameterExtractor.extractParam(tradingStrategy.getParams(), MINIMUM_EMA_DIFFERENCE_IN_PERCENTAGE_TO_OPEN_SHORT_OR_NULL);
        Optional<String> rsiEventToOpen = parameterExtractor.extractParam(tradingStrategy.getParams(), RSI_EVENT_TO_OPEN_SHORT_OR_NULL);
        Integer maxIterationsWithinRsiOccurredToOpenShort = parameterExtractor.extractParam(tradingStrategy.getParams(), MAX_ITERATIONS_WITHIN_RSI_OCCURRED_TO_OPEN_SHORT).orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), MAX_ITERATIONS_WITHIN_RSI_OCCURRED_TO_OPEN_SHORT + " not found!"));

        return new OpeningEmaPositionParamsDto(minimumFastEmaGradientforShort,
                crossTypeToOpenPosition,
                maxIterationsWithinCrossOccurredToOpen,
                minimumEmaDifferenceInPercentageToOpen, rsiEventToOpen, maxIterationsWithinRsiOccurredToOpenShort, Order.PositionSide.SHORT);
    }


    private Decimal calculateRsi(StrategyIteration iteration, TradingStrategy tradingStrategy, Date actualDate) throws IterationException {
        Decimal rsi;
        try {
            Integer rsiPeriod = parameterExtractor.extractParam(tradingStrategy.getParams(),
                    RSI_PERIOD).orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), RSI_PERIOD + " not found!"));
            rsi = rsiCalculator.calculateRsiWithStrategy(tradingStrategy, actualDate, rsiPeriod);
        } catch (Exception e) {
            throw new IterationException(iteration.getTimeOfIteration(), "Can't calculate RSI, for iteration date:" + actualDate + " for eror:" + e.getMessage(), e);
        }
        return rsi;
    }

    private Decimal calculateFastEma(StrategyIteration iteration, TradingStrategy tradingStrategy, Date actualIterationDate) throws IterationException, ParameterExtractorException {
        Decimal fastEma;
        Integer fastSampler = parameterExtractor.extractParam(tradingStrategy.getParams(),
                FAST_SAMPLER).orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), FAST_SAMPLER + " not found!"));
        try {
            fastEma = emaCalculator.calculateEmaWithStrategy(tradingStrategy, fastSampler,
                    actualIterationDate);
        } catch (Exception e) {
            throw new IterationException(iteration.getTimeOfIteration(), "Can't calculate EMA, for iteration date: " + actualIterationDate + " for error:" + e.getMessage(), e);
        }
        return fastEma;
    }

    private Decimal calculateSlowEma(StrategyIteration iteration, TradingStrategy tradingStrategy, Date actualDate) throws IterationException, ParameterExtractorException {
        Decimal slowEma;
        Integer slowSampler = parameterExtractor.extractParam(tradingStrategy.getParams(),
                SLOW_SAMPLER).orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), RSI_PERIOD + " not found!"));
        try {
            slowEma = emaCalculator.calculateEmaWithStrategy(tradingStrategy, slowSampler, actualDate);
        } catch (Exception e) {
            throw new IterationException(iteration.getTimeOfIteration(), "Can't calculate EMA, for iteration date:" + actualDate + " for eror:" + e.getMessage(), e);
        }
        return slowEma;
    }


    private Optional<Decimal> calculateGradient(Decimal actualFastEma, Optional<StrategyIteration> optLastIteration)
            throws IterationException {
        if (optLastIteration.isEmpty()) {
            return Optional.empty();
        }
        StrategyIteration strategyIteration = optLastIteration.get();
        try {
            IterationAdditionalData lastIterationAdditionalData =
                    IterationAdditionalData.deserialize(strategyIteration);

            double lastOneFastEma = lastIterationAdditionalData.getFastEma();

            return Optional.of(
                    gradientCalculator.calculate(new Decimal(lastOneFastEma), actualFastEma)
            );
        } catch (GradientCalculatorException | JsonProcessingException e) {
            throw new IterationException(
                    strategyIteration.getTimeOfIteration(),
                    "Can't calculate EMA gradient. Please check the EMA values.",
                    e
            );
        }
    }

    private static TrendType calculateTrendByEmaFastSlow(StrategyIteration iteration, Decimal slowEma, Decimal fastEma)
            throws IterationException {
        if (isUpTrend(slowEma, fastEma)) {
            return TrendType.UP_TREND;
        } else if (isDownTrend(slowEma, fastEma)) {
            return TrendType.DOWN_TREND;
        } else {
            log.error("Can't establish Trend! Please check It!");
            throw new IterationException(iteration.getTimeOfIteration(), "Can't establish Trend! Please check It!",
                    new Throwable());
        }
    }


    private static boolean isDownTrend(Decimal slowEma, Decimal fastEma) {
        return fastEma.compareTo(slowEma) < 0;
    }

    private static boolean isUpTrend(Decimal slowEma, Decimal fastEma) {
        return fastEma.compareTo(slowEma) >= 0;
    }

    private StrategyIteration initStrategyIteration(StrategyIteration strategyIteration) {
        StrategyIterationLog strategyIterationLog = new StrategyIterationLog();
        strategyIterationLog.setStrategyIteration(strategyIteration);
        strategyIterationLog.setOperationDone(StrategyIterationLog.OperationDone.NOTHING);

        List<StrategyIterationLog> strategyIterationLogList = new ArrayList<>();
        strategyIterationLogList.add(strategyIterationLog);
        strategyIteration.setStrategyIterationLogList(strategyIterationLogList);

        return strategyIteration;
    }

    private IterationAdditionalData createAdditionalDataIteration(Decimal slowEma, Decimal fastEma, Decimal rsi, Decimal closePrice) {
        IterationAdditionalData additionalData = new IterationAdditionalData();
        additionalData.setFastEma(fastEma.doubleValue());
        additionalData.setSlowEma(slowEma.doubleValue());
        additionalData.setRsi(rsi.doubleValue());
        additionalData.setClosingPrice(closePrice.doubleValue());
        return additionalData;
    }

}


