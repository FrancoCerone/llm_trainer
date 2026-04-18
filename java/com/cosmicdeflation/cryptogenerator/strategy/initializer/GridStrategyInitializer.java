package com.cosmicdeflation.cryptogenerator.strategy.initializer;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIterationLog;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.repository.TradingStrategyRepository;
import com.cosmicdeflation.cryptogenerator.service.AssetServiceCacheDecorator;
import com.cosmicdeflation.cryptogenerator.service.*;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractor;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.cosmicdeflation.cryptogenerator.dto.GridDto.upperPriceIsGreaterOrEqualTo;
import static com.cosmicdeflation.cryptogenerator.dto.GridDto.upperPriceIsLessOrEqualTo;
import static com.cosmicdeflation.cryptogenerator.strategy.param.grid.GridStrategyParams.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class GridStrategyInitializer implements StrategyInitializer {

    private final CandleStickService candleStickService;
    private final GridService gridService;
    private final OrderService orderService;
    private final TradeService tradeService;
    private final ParameterExtractor parameterExtractor;
    private final CandleStickStatService candleStickStatService;
    private final TradingStrategyRepository tradingStrategyRepository;
    private final AssetServiceCacheDecorator assetServiceCacheDecorator;

    @Override
    public StrategyIteration initialize(StrategyIteration strategyIteration)
            throws IterationException, AssetServiceException, ParameterExtractorException, OrderException {
        log.debug("Initializing grid strategy");
        List<StrategyIterationLog> strategyIterationLogList = new ArrayList<>();

        TradingStrategy tradingStrategy = initializeNullableParameters(strategyIteration.getTradingStrategy());
        //inizializzazione ordini
        Date startDate = tradingStrategy.getStartDate();
        String baseAsset = tradingStrategy.getBaseAsset();
        String quoteAsset = tradingStrategy.getQuoteAsset();
        Exchange exchange = Exchange.valueOf(tradingStrategy.getExchange());
        Market market = Market.valueOf(tradingStrategy.getMarket());
        IntervalType intervalType = tradingStrategy.getIntervalType();
        CandleStickDto candleStick = candleStickService
                .getCandleStick(startDate, baseAsset, quoteAsset, exchange, market, intervalType)
                .orElseThrow(() -> new IterationException(strategyIteration.getTimeOfIteration(), String.format(
                        "Can't retrieve candle for symbol=%s-%s, startDate=%s, exchange=%s, market=%s, intervalType=%s",
                        baseAsset,
                        quoteAsset,
                        startDate,
                        exchange,
                        market,
                        intervalType.name()
                )));

        Decimal currentPrice = candleStick.getClose();

        List<GridDto> grids = gridService.saveGrids(tradingStrategy, gridService.generateGrids(tradingStrategy));

        List<GridDto> sellGrids = grids.stream()
                .filter(upperPriceIsGreaterOrEqualTo(currentPrice))
                .toList();

        List<GridDto> buyGrids = grids.stream()
                .filter(upperPriceIsLessOrEqualTo(currentPrice))
                .toList();

        Decimal baseAmount = tradingStrategy.getBaseAssetAmount();
        Decimal quoteAmount = tradingStrategy.getQuoteAssetAmount();
        Decimal baseEquivalentQuoteAmount = quoteAmount.divide(candleStick.getClose());
        Decimal totalBaseAmount = baseEquivalentQuoteAmount.add(baseAmount);
        Decimal gridWidth = totalBaseAmount.divide(Decimal.valueOf(grids.size()));

        Decimal totalBaseAmountNeededForSellGrids = gridWidth.multiply(Decimal.valueOf(sellGrids.size()));
        Decimal totalBaseAmountNeededForBuyGrids = gridWidth.multiply(Decimal.valueOf(buyGrids.size()));

        if (totalBaseAmountNeededForSellGrids.lessThan(baseAmount)) {
            //converto un po' di base in quote
            Decimal missingBaseAmount = baseAmount.subtract(totalBaseAmountNeededForSellGrids);
            
            // Validate quantity before placing order
            if (!isValidQuantityForRebalancing(tradingStrategy, missingBaseAmount, currentPrice)) {
                String skipMessage = String.format("Skipping base to quote rebalancing: quantity %s is below minimum requirements", missingBaseAmount);
                log.warn(skipMessage);
                strategyIterationLogList.add(StrategyIterationLog.builder()
                        .logMessage(skipMessage)
                        .operationDone(StrategyIterationLog.OperationDone.NOTHING)
                        .build());
            } else {
                CreateNewOrder baseAssetSellOrderRequest = CreateNewOrder.builder()
                        .simulation(tradingStrategy.isSimulation())
                        .type(OrderType.MARKET)
                        .orderSide(OrderSide.SELL)
                        .market(Market.SPOT)
                        .baseAsset(baseAsset)
                        .quoteAsset(quoteAsset)
                        .exchange(exchange)
                        .quantity(missingBaseAmount)
                        .build();
                if (tradingStrategy.isSimulation()) {
                    //impostiamo il prezzo di vendita anche per gli ordini a mercato
                    //perché non c'è un modo semplice nel SimulatedSpotApi di recuperare il prezzo dell'asset
                    //nel momento in cui si effettua l'ordine
                    baseAssetSellOrderRequest.setPrice(currentPrice);
                }
                OrderDto order = orderService.createOrder(tradingStrategy, baseAssetSellOrderRequest);
                logOrder(order, strategyIterationLogList);
            }
        } else if (totalBaseAmountNeededForBuyGrids.lessThan(baseEquivalentQuoteAmount)) {
            //converto un po' di quote in base
            Decimal missingBaseEquivalentQuoteAmount = baseEquivalentQuoteAmount.subtract(totalBaseAmountNeededForBuyGrids);
            
            // Validate quantity before placing order
            if (!isValidQuantityForRebalancing(tradingStrategy, missingBaseEquivalentQuoteAmount, currentPrice)) {
                String skipMessage = String.format("Skipping quote to base rebalancing: quantity %s is below minimum requirements", missingBaseEquivalentQuoteAmount);
                log.warn(skipMessage);
                strategyIterationLogList.add(StrategyIterationLog.builder()
                        .logMessage(skipMessage)
                        .operationDone(StrategyIterationLog.OperationDone.NOTHING)
                        .build());
            } else {
                CreateNewOrder baseAssetBuyOrderRequest = CreateNewOrder.builder()
                        .simulation(tradingStrategy.isSimulation())
                        .type(OrderType.MARKET)
                        .orderSide(OrderSide.BUY)
                        .market(Market.SPOT)
                        .baseAsset(baseAsset)
                        .quoteAsset(quoteAsset)
                        .exchange(exchange)
                        .quantity(missingBaseEquivalentQuoteAmount)
                        .build();

                if (tradingStrategy.isSimulation()) {
                    //impostiamo il prezzo di acquisto anche per gli ordini a mercato
                    //perché non c'è un modo semplice nel SimulatedSpotApi di recuperare il prezzo dell'asset
                    //nel momento in cui si effettua l'ordine
                    baseAssetBuyOrderRequest.setPrice(currentPrice);
                }

                OrderDto order = orderService.createOrder(tradingStrategy, baseAssetBuyOrderRequest);
                logOrder(order, strategyIterationLogList);
            }
        } else if (totalBaseAmountNeededForSellGrids.equalTo(baseAmount)
                && totalBaseAmountNeededForBuyGrids.equalTo(baseEquivalentQuoteAmount)) {
            logEqualAmounts(totalBaseAmountNeededForSellGrids, baseAmount, totalBaseAmountNeededForBuyGrids, baseEquivalentQuoteAmount, strategyIterationLogList);
        } else {
            throw new IterationException(strategyIteration.getTimeOfIteration(), String.format(
                    "Given base asset amount %s is not less than or equal to the required base asset amount %s%n" +
                            "Given quote asset amount %s (equivalent to base amount %s) is not less than or equal to required equivalent base asset amount %s",
                    baseAmount, totalBaseAmountNeededForSellGrids, quoteAmount, baseEquivalentQuoteAmount, baseEquivalentQuoteAmount));
        }

        createSellOrders(sellGrids, tradingStrategy, gridWidth, strategyIterationLogList);

        createBuyOrders(buyGrids, tradingStrategy, gridWidth, strategyIterationLogList);

        strategyIteration.setStrategyIterationLogList(strategyIterationLogList);
        return strategyIteration;
    }

    private TradingStrategy initializeNullableParameters(TradingStrategy tradingStrategy) throws ParameterExtractorException {
        log.debug("Initializing nullable parameters");
        Optional<Decimal> optionalLowerPrice = parameterExtractor.extractParam(tradingStrategy.getParams(), LOWER_PRICE);
        Optional<Decimal> optionalUpperPrice = parameterExtractor.extractParam(tradingStrategy.getParams(), UPPER_PRICE);

        Decimal lowerPricePercentage = parameterExtractor.extractParam(tradingStrategy.getParams(), LOWER_PRICE_PERCENTAGE).orElse(Decimal.ZERO);
        Decimal upperPricePercentage = parameterExtractor.extractParam(tradingStrategy.getParams(), UPPER_PRICE_PERCENTAGE).orElse(Decimal.ZERO);

        CandleStickStat candleStickStat;
        try {
            candleStickStat = optionalLowerPrice.isEmpty() || optionalUpperPrice.isEmpty() ?
                    candleStickStatService.getCandleStickStat(tradingStrategy)
                    : null;
        } catch (AssetServiceException e) {
            throw new ParameterExtractorException("Cannot retrieve candlestick stats to set lower or upper price", e);
        }

        Decimal lowerPriceMultiplyFactor = Decimal.valueOf(1).add(lowerPricePercentage.divide(Decimal.valueOf(100)));
        Decimal lowerPrice = optionalLowerPrice
                .orElseGet(() -> candleStickStat.getCloseStat().getMin().multiply(lowerPriceMultiplyFactor));

        Decimal upperPriceMultiplyFactor = Decimal.valueOf(1).subtract(upperPricePercentage.divide(Decimal.valueOf(100)));
        Decimal upperPrice = optionalUpperPrice
                .orElseGet(() -> candleStickStat.getCloseStat().getMax().multiply(upperPriceMultiplyFactor));


        tradingStrategy.getParams().put(LOWER_PRICE.getName(), lowerPrice);
        tradingStrategy.getParams().put(UPPER_PRICE.getName(), upperPrice);

        return tradingStrategyRepository.save(tradingStrategy);
    }

    private void createBuyOrders(List<GridDto> buyGrids, TradingStrategy tradingStrategy, Decimal gridWidth, List<StrategyIterationLog> strategyIterationLogList) throws OrderException {
        log.debug("Creating limit buy orders");
        for (GridDto grid : buyGrids) {
            CreateNewOrder buyOrderRequest = CreateNewOrder.builder()
                    .simulation(tradingStrategy.isSimulation())
                    .type(OrderType.LIMIT)
                    .orderSide(OrderSide.BUY)
                    .market(Market.SPOT)
                    .baseAsset(tradingStrategy.getBaseAsset())
                    .quoteAsset(tradingStrategy.getQuoteAsset())
                    .exchange(Exchange.valueOf(tradingStrategy.getExchange()))
                    .price(grid.getLowerPrice())
                    .quantity(gridWidth)
                    .build();

            OrderDto buyOrderDto = orderService.createOrder(tradingStrategy, buyOrderRequest);

            tradeService.openTrade(buyOrderDto);
            String openTradeLogMessage = String.format(
                    "Trade opened with %s order %s with price %s and quantity %s",
                    buyOrderDto.getSide(),
                    buyOrderDto.getId(),
                    buyOrderDto.getPrice(),
                    buyOrderDto.getOriginalQuantity()
            );
            log.info(openTradeLogMessage);
            StrategyIterationLog openTradeIterationLog = StrategyIterationLog.builder()
                    .logMessage(openTradeLogMessage)
                    .operationDone(StrategyIterationLog.OperationDone.OPENED_TRADE)
                    .build();
            strategyIterationLogList.add(openTradeIterationLog);
        }
    }

    private void createSellOrders(List<GridDto> sellGrids, TradingStrategy tradingStrategy, Decimal gridWidth, List<StrategyIterationLog> strategyIterationLogList) throws OrderException {
        log.debug("Creating limit sell orders");
        for (GridDto grid : sellGrids) {
            CreateNewOrder sellOrderRequest = CreateNewOrder.builder()
                    .simulation(tradingStrategy.isSimulation())
                    .type(OrderType.LIMIT)
                    .orderSide(OrderSide.SELL)
                    .market(Market.SPOT)
                    .baseAsset(tradingStrategy.getBaseAsset())
                    .quoteAsset(tradingStrategy.getQuoteAsset())
                    .exchange(Exchange.valueOf(tradingStrategy.getExchange()))
                    .price(grid.getUpperPrice())
                    .quantity(gridWidth)
                    .build();

            OrderDto sellOrderDto = orderService.createOrder(tradingStrategy, sellOrderRequest);

            tradeService.openTrade(sellOrderDto);
            String openTradeLogMessage = String.format(
                    "Trade opened with %s order %s with price %s and quantity %s",
                    sellOrderDto.getSide(),
                    sellOrderDto.getId(),
                    sellOrderDto.getPrice(),
                    sellOrderDto.getOriginalQuantity()
            );
            log.info(openTradeLogMessage);
            StrategyIterationLog closeTradeIterationLog = StrategyIterationLog.builder()
                    .logMessage(openTradeLogMessage)
                    .operationDone(StrategyIterationLog.OperationDone.CLOSED_TRADE)
                    .build();
            strategyIterationLogList.add(closeTradeIterationLog);
        }
    }


    private void logOrder(OrderDto order, List<StrategyIterationLog> logList) {
        String logMessage = String.format("%s order %s with price %s and quantity %s",
                order.getSide(), order.getId(), order.getPrice(), order.getOriginalQuantity());
        log.info(logMessage);
        logList.add(StrategyIterationLog.builder()
                .logMessage(logMessage)
                .operationDone(StrategyIterationLog.OperationDone.OPENED_ORDERS)
                .build());
    }

    private void logEqualAmounts(Decimal sellGridsAmount, Decimal baseAmount, Decimal buyGridsAmount, Decimal quoteAmount, List<StrategyIterationLog> logList) {
        logList.add(StrategyIterationLog.builder()
                .logMessage(String.format("Total base amount needed for sell grids %s is equal to base amount %s", sellGridsAmount, baseAmount))
                .operationDone(StrategyIterationLog.OperationDone.NOTHING)
                .build());
        logList.add(StrategyIterationLog.builder()
                .logMessage(String.format("Total base amount needed for buy grids %s is equal to base equivalent quote amount %s", buyGridsAmount, quoteAmount))
                .operationDone(StrategyIterationLog.OperationDone.NOTHING)
                .build());
    }

    private boolean isValidQuantityForRebalancing(TradingStrategy tradingStrategy, Decimal quantity, Decimal price) {
        try {
            ExchangeInfo exchangeInfo = assetServiceCacheDecorator.getExchangeInfo(
                    tradingStrategy.getBaseAsset(),
                    tradingStrategy.getQuoteAsset(),
                    tradingStrategy.getExchange(),
                    Market.SPOT.name()
            );
            
            // Check minimum lot size
            if (quantity.lessThan(exchangeInfo.getMinLotSize())) {
                log.warn("Quantity {} is below minimum lot size {}", quantity, exchangeInfo.getMinLotSize());
                return false;
            }
            
            // Check minimum notional value
            Decimal notionalValue = quantity.multiply(price);
            if (notionalValue.lessThan(exchangeInfo.getMinNotional())) {
                log.warn("Notional value {} (quantity {} * price {}) is below minimum notional {}", 
                        notionalValue, quantity, price, exchangeInfo.getMinNotional());
                return false;
            }
            
            return true;
        } catch (Exception e) {
            log.error("Error validating quantity for rebalancing", e);
            return false;
        }
    }
}
