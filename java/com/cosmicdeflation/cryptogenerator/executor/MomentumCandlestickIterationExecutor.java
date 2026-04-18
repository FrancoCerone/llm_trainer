package com.cosmicdeflation.cryptogenerator.executor;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateTPSLRequest;
import com.cosmicdeflation.cryptogenerator.entity.*;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SimulatedUsdtMarginApi;
import com.cosmicdeflation.cryptogenerator.factory.OrderFactory;
import com.cosmicdeflation.cryptogenerator.service.QuantityCalculationService;
import com.cosmicdeflation.cryptogenerator.specification.OrderFilterCriteria;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import com.cosmicdeflation.cryptogenerator.strategy.param.momentum.SequenceOpenAction;

import static com.cosmicdeflation.cryptogenerator.strategy.param.momentum.MomentumCandlestickStrategyParams.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class MomentumCandlestickIterationExecutor extends AbstractIterationExecutor {

    private final QuantityCalculationService quantityCalculationService;


    @Override
    public StrategyType getStrategyType() {
        return StrategyType.MOMENTUM_CANDLESTICK;
    }

    @Override
    protected StrategyIteration doIteration(StrategyIteration iteration) throws IterationException, ParameterExtractorException, OrderException {
        initIterationLog(iteration);

        Optional<Trade> openTradeOpt = getOpenTrade(iteration.getTradingStrategy());
        if (openTradeOpt.isPresent()) {
            Trade openTrade = openTradeOpt.get();
            Order openOrder = openTrade.getOpenOrder();
            OrderDto order = orderService.getOrder(openOrder.getId());
            if (order.getStatus().equals(OrderStatus.FILLED_BY_TPSL) || order.getStatus().equals(OrderStatus.LIQUIDATED)) {
                String orderId = (String) order.getAdditionalInfos().get(SimulatedUsdtMarginApi.CLOSE_ORDER_STR_ID);
                List<OrderDto> orders = orderService.findOrders(OrderFilterCriteria.builder().id(Integer.valueOf(orderId)).build());
                tradeService.closeTrade(OrderFactory.create(openOrder), orders.get(0));
                appendLog(iteration, "Closed Order for liquidation or TPSL");
            }
        } else {
            TradingStrategy strategy = iteration.getTradingStrategy();

            Integer minIterationsBetween = parameterExtractor.extractParam(strategy.getParams(), MIN_ITERATIONS_BETWEEN_TWO_POSITIONS)
                    .orElse(0);
            Optional<Trade> lastClosedTrade = getLastClosedTrade(strategy);
            if (!canOpenByIterationDistance(lastClosedTrade, iteration, minIterationsBetween)) {
                appendLog(iteration, "Signal blocked by MIN_ITERATIONS_BETWEEN_TWO_POSITIONS");
                return iteration;
            }

            Date iterationTime = iteration.getTimeOfIteration();

            Optional<CandleStickDto> candleOpt;
            try {
                candleOpt = getCandleStick(iterationTime, strategy);
            } catch (AssetServiceException e) {
                throw new IterationException(iteration.getTimeOfIteration(), "Can't retrieve candlestick for momentum iteration", e);
            }
            if (candleOpt.isEmpty()) {
                iteration.setStatus(StrategyIteration.IterationStatus.CANDLESTICK_MISSING);
                appendLog(iteration, "CANDLESTICK_MISSING");
                return iteration;
            }

            CandleStickDto currentCandle = candleOpt.get();
            int consecutiveCandles = parameterExtractor.extractParam(strategy.getParams(), CONSECUTIVE_CANDLES)
                    .orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), CONSECUTIVE_CANDLES + " not found"));
            Decimal minBodyPercentage = parameterExtractor.extractParam(strategy.getParams(), MIN_BODY_PERCENTAGE)
                    .orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), MIN_BODY_PERCENTAGE + " not found"));

            List<CandleStickDto> previousCandles;
            try {
                previousCandles = candleStickService.getPreviousCandleSticks(currentCandle, consecutiveCandles);
            } catch (AssetServiceException e) {
                throw new IterationException(iteration.getTimeOfIteration(), "Can't retrieve previous candlesticks", e);
            }
            if (previousCandles.size() < consecutiveCandles) {
                appendLog(iteration, "Not enough previous candles for momentum signal");
                return iteration;
            }

            boolean allGreen = previousCandles.stream().allMatch(this::isGreenCandle);
            boolean allRed = previousCandles.stream().allMatch(this::isRedCandle);
            if (!allGreen && !allRed) {
                appendLog(iteration, "Sequence not uniform, no signal");
                return iteration;
            }

            CandleStickDto lastClosedCandle = previousCandles.get(0);
            Decimal bodyPercentage = calculateBodyPercentage(lastClosedCandle);
            if (bodyPercentage.lessThan(minBodyPercentage)) {
                appendLog(iteration, "Signal discarded, body percentage too low:" + bodyPercentage + " < " + minBodyPercentage + " %");
                return iteration;
            }

            SequenceOpenAction sequenceAction = allGreen
                    ? parameterExtractor.extractParam(strategy.getParams(), ACTION_ON_SEQUENCE_GREEN)
                    .orElse(SequenceOpenAction.OPEN_SHORT)
                    : parameterExtractor.extractParam(strategy.getParams(), ACTION_ON_SEQUENCE_RED)
                    .orElse(SequenceOpenAction.OPEN_LONG);
            if (sequenceAction == SequenceOpenAction.NOTHING) {
                appendLog(iteration, "Sequence signal ignored (ACTION_ON_SEQUENCE_" + (allGreen ? "GREEN" : "RED") + "=NOTHING)");
                return iteration;
            }
            PositionSide sideToOpen = sequenceAction == SequenceOpenAction.OPEN_LONG
                    ? PositionSide.LONG
                    : PositionSide.SHORT;

            boolean validateCurrentCandleColor = parameterExtractor
                    .extractParam(strategy.getParams(), VALIDATE_CURRENT_CANDLE_COLOR)
                    .orElse(false);
            if (validateCurrentCandleColor) {
                if (sideToOpen.equals(PositionSide.LONG)) {
                    if (currentCandle.getOpen().lessThan(lastClosedCandle.getClose())) {
                        appendLog(iteration, "Signal discarded, current candle not red");
                        return iteration;
                    }
                }
                if (sideToOpen.equals(PositionSide.SHORT)) {
                    if (currentCandle.getClose().lessThan(lastClosedCandle.getOpen())) {
                        appendLog(iteration, "Signal discarded, current candle not green");
                        return iteration;
                    }
                }
            }
            OrderDto order = openPosition(strategy, currentCandle.getClose(), sideToOpen);
            setTakeProfitAndStopLoss(iteration, order, currentCandle);
            tradeService.openTrade(order);

            iteration.getStrategyIterationLogList().get(0).setOperationDone(StrategyIterationLog.OperationDone.OPENED_ORDERS);
            appendLog(iteration, "Opened " + sideToOpen + " due to momentum sequence");

        }


        return iteration;
    }

    @Override
    protected void onStrategyTerminated(TradingStrategy strategy, StrategyIteration iteration) throws IterationException, OrderException {
        initIterationLog(iteration);
        Optional<Trade> openTradeOpt = getOpenTrade(strategy);
        if (openTradeOpt.isEmpty()) {
            return;
        }

        if (openTradeOpt.isPresent()) {
            Trade openTrade = openTradeOpt.get();
            OrderDto updatedOrderDto = orderService.getOrder(openTrade.getOpenOrder().getId());

            if (updatedOrderDto.getStatus().equals(OrderStatus.FILLED_BY_TPSL) || updatedOrderDto.getStatus().equals(OrderStatus.LIQUIDATED)) {
                String orderId = (String) updatedOrderDto.getAdditionalInfos().get(SimulatedUsdtMarginApi.CLOSE_ORDER_STR_ID);
                List<OrderDto> orders = orderService.findOrders(OrderFilterCriteria.builder().id(Integer.valueOf(orderId)).build());
                tradeService.closeTrade(updatedOrderDto, orders.get(0));
                appendLog(iteration, "Closed Order for liquidation or TPSL");
            } else {
                Optional<CandleStickDto> candleOpt;
                try {
                    candleOpt = getCandleStick(iteration.getTimeOfIteration(), strategy);
                } catch (AssetServiceException e) {
                    throw new IterationException(iteration.getTimeOfIteration(), "Can't retrieve candlestick for strategy termination", e);
                }
                if (candleOpt.isEmpty()) {
                    throw new IterationException(iteration.getTimeOfIteration(), "Missing candlestick to close open momentum position at strategy end");
                }
                CandleStickDto candle = candleOpt.get();
                CreateNewOrder closeRequest = CreateNewOrder.builder()
                        .simulation(strategy.isSimulation())
                        .type(OrderType.MARKET)
                        .orderSide(OrderSide.SELL)
                        .market(Market.valueOf(strategy.getMarket()))
                        .positionSide(updatedOrderDto.getPositionSide())
                        .baseAsset(strategy.getBaseAsset())
                        .quoteAsset(strategy.getQuoteAsset())
                        .price(candle.getClose())
                        .leverRate(updatedOrderDto.getLeverage())
                        .exchange(Exchange.valueOf(strategy.getExchange()))
                        .quantity(updatedOrderDto.getExecutedQuantity())
                        .build();

                updatedOrderDto.setStatus(OrderStatus.FILLED);

                orderService.updateOrder(updatedOrderDto, iteration.getTimeOfIteration());
                OrderDto closeOrder = orderService.closeOrder(closeRequest, strategy);
                tradeService.closeTrade(updatedOrderDto, closeOrder);

            }
        }


    }

    private void setTakeProfitAndStopLoss(StrategyIteration iteration, OrderDto order, CandleStickDto candleStickDto) throws ParameterExtractorException, IterationException, OrderException {
        Decimal takeProfitPercentage;
        Decimal stopLossPercentage;
        if (order.getPositionSide().equals(PositionSide.LONG)) {
            takeProfitPercentage = parameterExtractor.extractParam(iteration.getTradingStrategy().getParams(), TAKE_PROFIT_ON_OPERATION_LONG)
                    .orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), TAKE_PROFIT_ON_OPERATION_LONG + " not found"));
            stopLossPercentage = parameterExtractor.extractParam(iteration.getTradingStrategy().getParams(), STOP_LOSS_ON_OPERATION_LONG)
                    .orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), STOP_LOSS_ON_OPERATION_LONG + " not found"));
        } else {
            takeProfitPercentage = parameterExtractor.extractParam(iteration.getTradingStrategy().getParams(), TAKE_PROFIT_ON_OPERATION_SHORT)
                    .orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), TAKE_PROFIT_ON_OPERATION_SHORT + " not found"));
            stopLossPercentage = parameterExtractor.extractParam(iteration.getTradingStrategy().getParams(), STOP_LOSS_ON_OPERATION_SHORT)
                    .orElseThrow(() -> new IterationException(iteration.getTimeOfIteration(), STOP_LOSS_ON_OPERATION_SHORT + " not found"));
        }

        Decimal hundred = Decimal.valueOf(100);
        Decimal takeProfitPrice;
        Decimal stopLossPrice;
        if (order.getPositionSide().equals(PositionSide.LONG)) {
            takeProfitPrice = candleStickDto.getHigh().add(candleStickDto.getHigh().multiply(takeProfitPercentage).divide(hundred));
            stopLossPrice = candleStickDto.getLow().subtract(candleStickDto.getLow().multiply(stopLossPercentage).divide(hundred));
        } else {
            takeProfitPrice = candleStickDto.getLow().subtract(candleStickDto.getLow().multiply(takeProfitPercentage).divide(hundred));
            stopLossPrice = candleStickDto.getHigh().add(candleStickDto.getHigh().multiply(stopLossPercentage).divide(hundred));
        }

        UpdateTPSLRequest tpslRequest = UpdateTPSLRequest.builder()
                .takeProfitPrice(takeProfitPrice)
                .stopLossPrice(stopLossPrice)
                .build();
        orderService.createTPSL(order.getId(), tpslRequest);
    }

    private OrderDto openPosition(TradingStrategy strategy, Decimal closePrice, PositionSide side) throws ParameterExtractorException, OrderException {
        Integer leverage = parameterExtractor.extractParam(strategy.getParams(), LEVERAGE).orElse(1);
        Decimal quantity = quantityCalculationService.calculateBaseAssetQuantity(strategy, closePrice)
                .multiply(Decimal.valueOf(leverage));
        CreateNewOrder request = CreateNewOrder.builder()
                .exchange(Exchange.valueOf(strategy.getExchange()))
                .baseAsset(strategy.getBaseAsset())
                .quoteAsset(strategy.getQuoteAsset())
                .orderSide(OrderSide.BUY)
                .positionSide(side)
                .type(OrderType.MARKET)
                .leverRate(leverage)
                .quantity(quantity)
                .price(closePrice)
                .market(Market.valueOf(strategy.getMarket()))
                .simulation(strategy.isSimulation())
                .build();
        return orderService.createOrder(strategy, request);
    }

    private boolean canOpenByIterationDistance(Optional<Trade> lastTrade, StrategyIteration iteration, Integer minIterationsBetween) {

        if (lastTrade.isEmpty()) {
            return true;
        }
        if (minIterationsBetween == null || minIterationsBetween <= 0) {
            return true;
        }

        Date timeOfCreation = lastTrade.get().getCloseOrder().getTimeOfCreation();
        long numberFromLastClodesOrder = IntervalUtils.calculateNumberOfElementByIntervalType(timeOfCreation, iteration.getTimeOfIteration(), iteration.getTradingStrategy().getIntervalType());
        return numberFromLastClodesOrder >= minIterationsBetween;
    }

    private Optional<Trade> getOpenTrade(TradingStrategy strategy) {
        return tradeService.getOpenTradeByStrategy(strategy);
    }

    private Optional<Trade> getLastClosedTrade(TradingStrategy strategy) {
        return tradeService.getLastClosedTradeByStrategy(strategy);
    }

    private boolean hasOpenPosition(TradingStrategy strategy) {
        return getOpenTrade(strategy).isPresent();
    }

    private Decimal calculateBodyPercentage(CandleStickDto candle) {
        if (candle.getOpen().equalTo(Decimal.ZERO)) {
            return Decimal.ZERO;
        }
        Decimal body = candle.getClose().subtract(candle.getOpen()).abs();
        return body.multiply(Decimal.valueOf(100)).divide(candle.getOpen());
    }

    private boolean isGreenCandle(CandleStickDto candle) {
        return candle.getOpen().lessThan(candle.getClose());
    }

    private boolean isRedCandle(CandleStickDto candle) {
        return candle.getClose().lessThan(candle.getOpen());
    }

    private void initIterationLog(StrategyIteration iteration) {
        StrategyIterationLog logEntry = new StrategyIterationLog();
        logEntry.setStrategyIteration(iteration);
        logEntry.setOperationDone(StrategyIterationLog.OperationDone.NOTHING);
        List<StrategyIterationLog> logList = new ArrayList<>();
        logList.add(logEntry);
        iteration.setStrategyIterationLogList(logList);
    }


    private void appendLog(StrategyIteration iteration, String message) {
        StrategyIterationLog logEntry = iteration.getStrategyIterationLogList().get(0);
        String current = logEntry.getLogMessage();
        logEntry.setLogMessage(current == null ? message : current + " | " + message);
    }
}
