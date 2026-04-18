package com.cosmicdeflation.cryptogenerator.executor;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.Order.Status;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIterationLog;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.service.GridService;
import com.cosmicdeflation.cryptogenerator.specification.OrderFilterCriteria;
import com.cosmicdeflation.cryptogenerator.strategy.grid.GridStrategyUtil;
import com.cosmicdeflation.cryptogenerator.strategy.initializer.StrategyInitializer;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import com.cosmicdeflation.cryptogenerator.utils.NumberUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.cosmicdeflation.cryptogenerator.strategy.param.grid.GridStrategyParams.LOWER_PRICE;
import static com.cosmicdeflation.cryptogenerator.strategy.param.grid.GridStrategyParams.UPPER_PRICE;

@Slf4j
@Component
@RequiredArgsConstructor
public class GridIterationExecutor extends AbstractIterationExecutor {

    private final StrategyInitializer gridStrategyInitializer;
    private final GridService gridService;

    @Override
    public StrategyIteration initializeStrategyOnFirstIteration(StrategyIteration strategyIteration) throws IterationException, AssetServiceException, ParameterExtractorException, OrderException {
        return gridStrategyInitializer.initialize(strategyIteration);
    }

    private Optional<StrategyIteration> handlePriceOutOfRange(TradingStrategy strategy, CandleStickDto candleStick, StrategyIteration strategyIteration) throws ParameterExtractorException {
        Decimal closePrice = candleStick.getClose();
        Decimal lowerPrice = parameterExtractor.extractParam(strategy.getParams(), LOWER_PRICE).orElseThrow(() -> new IllegalArgumentException(LOWER_PRICE + " not found!"));
        Decimal upperPrice = parameterExtractor.extractParam(strategy.getParams(), UPPER_PRICE).orElseThrow(() -> new IllegalArgumentException(UPPER_PRICE + " not found!"));
        if (closePrice.lessThan(lowerPrice) || closePrice.greaterThan(upperPrice)) {
            String logMessage = String.format("Current price %s is out of grid range [%s,%s]", NumberUtils.format(closePrice), lowerPrice, upperPrice);
            log.info(logMessage);
            StrategyIterationLog strategyIterationLog = StrategyIterationLog.builder()
                    .operationDone(StrategyIterationLog.OperationDone.NOTHING)
                    .logMessage(logMessage)
                    .build();
            List<StrategyIterationLog> logs = new ArrayList<>();
            logs.add(strategyIterationLog);
            strategyIteration.setStrategyIterationLogList(logs);
            strategyIterationLog.setStrategyIteration(strategyIteration);
            return Optional.of(strategyIteration);
        }

        return Optional.empty();
    }

    @Override
    protected void onStrategyTerminated(TradingStrategy strategy, StrategyIteration iteration) throws IterationException {

        OrderFilterCriteria filterCriteria = OrderFilterCriteria.builder()
                .tradingStrategy(strategy)
                .status(Status.NEW)
                .build();
        List<OrderDto> openOrders = orderService.findOrders(filterCriteria);
        openOrders.forEach(order -> {
            try {
                orderService.cancelOrder(order.getId());
            } catch (Exception e) {
                log.error("Could not cancel order: {}", e.getMessage(), e);
            }
        });
    }

    @Override
    protected StrategyIteration doIteration(StrategyIteration strategyIteration) throws IterationException, ParameterExtractorException, OrderException {

        TradingStrategy tradingStrategy = strategyIteration.getTradingStrategy();

        //Date timeOfIteration
        Date timeOfIteration = strategyIteration.getTimeOfIteration();
        Optional<CandleStickDto> optionalCandleStick = Optional.empty();
        try {
            optionalCandleStick = getCandleStick(timeOfIteration, tradingStrategy);
        } catch (AssetServiceException e) {
            throw new IterationException(strategyIteration.getTimeOfIteration(), "Can't retrieve Candlestick for time: " + timeOfIteration + " for TradingStrategy: " + tradingStrategy);
        }
        if (optionalCandleStick.isEmpty()) {
            String logMessage = String.format("Couldn't find candlestick for %s and strategy %d", timeOfIteration, tradingStrategy.getId());
            log.info(logMessage);
            StrategyIterationLog strategyIterationLog = StrategyIterationLog.builder()
                    .operationDone(StrategyIterationLog.OperationDone.NOTHING)
                    .logMessage(logMessage)
                    .build();
            List<StrategyIterationLog> logs = new ArrayList<>();
            logs.add(strategyIterationLog);
            strategyIteration.setStrategyIterationLogList(logs);
            strategyIteration.setStatus(StrategyIteration.IterationStatus.CANDLESTICK_MISSING);
            return strategyIteration;
        }

        CandleStickDto candleStick = optionalCandleStick.get();

        Optional<StrategyIteration> optionalPriceOutOfRangeStrategyIteration = handlePriceOutOfRange(tradingStrategy, candleStick, strategyIteration);
        if (optionalPriceOutOfRangeStrategyIteration.isPresent()) {
            return optionalPriceOutOfRangeStrategyIteration.get();
        }
        CandleStickDto previousCandlestick;
        try {
            previousCandlestick = candleStickService.getPreviousCandleStick(candleStick).orElse(candleStick);
        } catch (AssetServiceException e) {
            log.error("Can't retrieve previous Candlestick for candleStick: {}", candleStick, e);
            throw new IterationException(strategyIteration.getTimeOfIteration(), "Can't retrieve previous Candlestick for candleStick: " + e.getMessage(), e);
        }

        //@TODO inserire nella classe Decimal due metodi statici per tornare min e max
        Double minPrice = Math.min(previousCandlestick.getLow().doubleValue(), candleStick.getLow().doubleValue());
        Double maxPrice = Math.max(previousCandlestick.getHigh().doubleValue(), candleStick.getHigh().doubleValue());

        OrderFilterCriteria newOrderFilterCriteria = OrderFilterCriteria.builder()
                .tradingStrategy(tradingStrategy)
                .status(Order.Status.NEW)
                .build();
        //In case of simulation I check only new orders within a range of price for efficiency
        if (tradingStrategy.isSimulation()) {
            newOrderFilterCriteria.setPriceGreaterThanOrEqualTo(minPrice);
            newOrderFilterCriteria.setPriceLessThanOrEqualTo(maxPrice);
        }

        List<Order> newOrders = resourceAccessService.findOrders(newOrderFilterCriteria);

        List<StrategyIterationLog> strategyIterationLogList = new ArrayList<>();
        String checkingNewOrdersLogNMessage = String.format(
                "Checking %s new orders with price between %s and %s",
                newOrders.size(), minPrice, maxPrice
        );
        log.info(checkingNewOrdersLogNMessage);

        for (Order order : newOrders) {
            OrderDto updatedOrder;
            updatedOrder = orderService.getOrder(order.getId());
            if (updatedOrder.getStatus() == OrderStatus.NEW) {
                log.debug("{} order {} with price {} has NOT been executed", updatedOrder.getSide(), updatedOrder.getPrice().format(), updatedOrder.getId());
            }

            //quindi se è stato eseguito allora
            if (updatedOrder.hasBeenClosed()) {
                String executedOrderLogMessage = String.format("%s order %s has been executed", updatedOrder.getSide(), updatedOrder.getId());
                log.debug(executedOrderLogMessage);
                StrategyIterationLog executedOrderIterationLog = StrategyIterationLog.builder()
                        .logMessage(executedOrderLogMessage)
                        .operationDone(StrategyIterationLog.OperationDone.CLOSED_ORDERS)
                        .build();
                strategyIterationLogList.add(executedOrderIterationLog);

                //devo piazzare un ordine uguale e contrario
                OrderSide executedOrderSide = updatedOrder.getSide();


                List<GridDto> grids = gridService.findByStrategy(tradingStrategy);
                Decimal price = executedOrderSide == OrderSide.SELL ?
                        GridStrategyUtil.getMaxLowerPrice(grids, order.getPrice()) :
                        GridStrategyUtil.getMinUpperPrice(grids, order.getPrice());

                OrderSide createOrderSide = OrderSide.getOpposite(executedOrderSide);

                CreateNewOrder orderRequest = CreateNewOrder.builder()
                        .simulation(tradingStrategy.isSimulation())
                        .type(OrderType.LIMIT)
                        .orderSide(createOrderSide)
                        .market(Market.SPOT)
                        .baseAsset(updatedOrder.getBaseAsset())
                        .quoteAsset(updatedOrder.getQuoteAsset())
                        .exchange(updatedOrder.getExchange())
                        .price(price)
                        .quantity(updatedOrder.getExecutedQuantity())
                        .build();

                OrderDto createdOrder = orderService.createOrder(tradingStrategy, orderRequest);

                //devo capire se l'ordine updatedOrder è stato un ordine di apertura trade o chiusura trade
                //perché se era di apertura trade allora chioudo il trade
                //se era di chiusura allora apro il trade

                String tradeAction;
                if (tradeService.isOpenTradeOrder(updatedOrder)) {
                    tradeService.closeTrade(updatedOrder, createdOrder);
                    tradeAction = "closed";
                } else {
                    tradeService.openTrade(createdOrder);
                    tradeAction = "opened";
                }

                String tradeLogMessage = String.format(
                        "Trade %s with %s order %s with price %s and quantity %s",
                        tradeAction,
                        createdOrder.getSide(),
                        createdOrder.getId(),
                        createdOrder.getPrice(),
                        createdOrder.getOriginalQuantity()
                );
                log.info(tradeLogMessage);
                StrategyIterationLog createOrderIterationLog = StrategyIterationLog.builder()
                        .logMessage(tradeLogMessage)
                        .operationDone(StrategyIterationLog.OperationDone.CLOSED_TRADE)
                        .build();
                strategyIterationLogList.add(createOrderIterationLog);
            }

            if (updatedOrder.hasBeenCancelledOrRejected()) {
                //@TODO gestire questa cosa
                //qui che si fa ? per ora si logga
                //poi si vede
                //sarebbe interessante capire perché è stata rigettata
                //immaginaiamo che oi acccedo a binance diretto e cancello l'ordine.
                //ecco lui se lo ritrova cancelled
            }
        }

        strategyIteration.setStatus(StrategyIteration.IterationStatus.DONE);
        strategyIteration.setStrategyIterationLogList(strategyIterationLogList);

        strategyIterationLogList.forEach(sil -> sil.setStrategyIteration(strategyIteration));
        strategyIteration.setStrategyIterationLogList(strategyIterationLogList);
        return strategyIteration;
    }


    @Override
    public StrategyType getStrategyType() {
        return StrategyType.GRID;
    }
}
