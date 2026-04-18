package com.cosmicdeflation.cryptogenerator.factory;

import com.binance.api.client.domain.account.NewOrderResponse;
import com.binance.api.client.domain.account.Trade;
import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.cosmicdeflation.cryptogenerator.utils.HuobiConverterUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.huobi.api.response.trade.SwapOrderInfoResponse;
import com.huobi.api.response.trade.SwapTpslHisordersResponse;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.*;

import static com.cosmicdeflation.cryptogenerator.entity.Order.Side.SELL;
import static com.cosmicdeflation.cryptogenerator.entity.Order.Type.MARKET;
import static com.cosmicdeflation.cryptogenerator.utils.HuobiConverterUtils.USDTM_CONTRACT_FACE_VALUE;
import static java.util.Objects.nonNull;

public class OrderFactory {


    private OrderFactory() {
    }

    public static OrderDto create(
            CreateNewOrder request,
            NewOrderResponse newOrderResponse,
            User authenticatedUser
    ) {

        OrderType orderType = OrderType.valueOf(newOrderResponse.getType().name());
        OrderSide orderSide = OrderSide.valueOf(newOrderResponse.getSide().name());
        PositionSide positionSide = request.getPositionSide();
        String baseAsset = request.getBaseAsset();
        String quoteAsset = request.getQuoteAsset();
        Exchange exchange = request.getExchange();
        Market market = request.getMarket();
        boolean simulation = request.isSimulation();
        OrderStatus orderStatus = OrderStatus.valueOf(newOrderResponse.getStatus().name());
        String exchangeOrderId = newOrderResponse.getOrderId().toString();
        Decimal price = Decimal.valueOf(newOrderResponse.getPrice());
        Decimal originalQuantity = Decimal.valueOf(newOrderResponse.getOrigQty());
        Decimal executedQuantity = Decimal.valueOf(newOrderResponse.getExecutedQty());
        FeeDto fee = FeeFactory.create(newOrderResponse.getFills());

        return OrderDto.builder()
                .type(orderType)
                .side(orderSide)
                .positionSide(positionSide)
                .baseAsset(baseAsset)
                .quoteAsset(quoteAsset)
                .exchange(exchange)
                .market(market)
                .simulation(simulation)
                .status(orderStatus)
                .exchangeOrderId(exchangeOrderId)
                .price(price)
                .originalQuantity(originalQuantity)
                .executedQuantity(executedQuantity)
                .fee(fee)
                .leverage(request.getLeverRate())
                .userId(authenticatedUser.getId())
                .build();
    }

    public static OrderDto create(Exchange exchange, SwapOrderInfoResponse swapOrderInfoResponse, Market market, User authenticatedUser) {

        FeeDto fee = FeeFactory.create(swapOrderInfoResponse);
        List<String> marketOrderPriceTypes = List.of("opponent_ioc", "opponent");
        SwapOrderInfoResponse.DataBean dataBean = swapOrderInfoResponse.getData().get(0);
        OrderType orderType = marketOrderPriceTypes.contains(dataBean.getOrderPriceType()) ? OrderType.MARKET : OrderType.LIMIT;
        Decimal price = Decimal.valueOf(dataBean.getPrice());
        Decimal originalQuantity = Decimal.valueOf(dataBean.getVolume());
        Decimal executedQuantity = Decimal.valueOf(dataBean.getVolume());
        Integer leverRate = dataBean.getLeverRate();

        Decimal finalOriginalQuantity = market == Market.USDT_M
                ? originalQuantity.multiply(USDTM_CONTRACT_FACE_VALUE)
                : originalQuantity;
        Decimal finalExecutedQuantity = market == Market.USDT_M
                ? executedQuantity.multiply(USDTM_CONTRACT_FACE_VALUE)
                : executedQuantity;
        return OrderDto.builder()
                //TODO: gestire meglio questa cosa perche ci sono altri valori possibili: https://huobiapi.github.io/docs/usdt_swap/v1/en/#cross-get-information-of-order
                .type(orderType)
                .side(HuobiConverterUtils.getSide(swapOrderInfoResponse))
                .positionSide(HuobiConverterUtils.getPositionSide(swapOrderInfoResponse))
                .baseAsset(HuobiConverterUtils.getBaseAsset(swapOrderInfoResponse))
                .quoteAsset(HuobiConverterUtils.getQuoteAsset(swapOrderInfoResponse))
                .exchange(exchange)
                .market(market)
                .simulation(false)
                .status(HuobiConverterUtils.getFromHuobiStatusCode(swapOrderInfoResponse))
                .exchangeOrderId(dataBean.getOrderIdStr())
                .price(price)
                .originalQuantity(finalOriginalQuantity)
                .executedQuantity(finalExecutedQuantity)
                .fee(fee)
                .leverage(leverRate)
                .userId(authenticatedUser.getId())
                .additionalInfos(buildAdditionalInfos(dataBean))
                .build();
    }

    private static Map<String, Object> buildAdditionalInfos(
            SwapOrderInfoResponse.DataBean dataBean) {

        Map<String, Object> map = new HashMap<>();

        // Identificativi
        putIfNotNull(map, "symbol", dataBean.getSymbol());
        putIfNotNull(map, "contractCode", dataBean.getContractCode());
        putIfNotNull(map, "clientOrderId", dataBean.getClientOrderId());
        putIfNotNull(map, "orderSource", dataBean.getOrderSource());
        putIfNotNull(map, "tradePartition", dataBean.getTradePartition());

        // Esecuzione
        putIfNotNull(map, "tradeVolume", dataBean.getTradeVolume());
        putIfNotNull(map, "tradeTurnover", dataBean.getTradeTurnover());
        putIfNotNull(map, "tradeAvgPrice", dataBean.getTradeAvgPrice());
        putIfNotNull(map, "profit", dataBean.getProfit());
        putIfNotNull(map, "realProfit", dataBean.getRealProfit());

        // Direzione / posizione
        putIfNotNull(map, "directionRaw", dataBean.getDirection());
        putIfNotNull(map, "offset", dataBean.getOffset());

        // Configurazione ordine
        putIfNotNull(map, "orderPriceType", dataBean.getOrderPriceType());
        putIfNotNull(map, "orderTypeRaw", dataBean.getOrderType());
        putIfNotNull(map, "reduceOnly", dataBean.getReduceOnly());
        putIfNotNull(map, "isTpsl", dataBean.getIsTpsl());
        putIfNotNull(map, "liquidationType", dataBean.getLiquidationType());
        putIfNotNull(map, "leverage", dataBean.getLeverRate());

        // Margin / Futures
        putIfNotNull(map, "marginAsset", dataBean.getMarginAsset());
        putIfNotNull(map, "marginFrozen", dataBean.getMarginFrozen());
        putIfNotNull(map, "marginMode", dataBean.getMarginMode());
        putIfNotNull(map, "marginAccount", dataBean.getMarginAccount());


        // Timestamp extra
        putIfNotNull(map, "canceledAt", dataBean.getCanceledAt());

        return map;
    }

    private static void putIfNotNull(Map<String, Object> map, String key, Object value) {
        if (value != null) {
            if (value instanceof BigDecimal) {
                map.put(key, Decimal.valueOf((BigDecimal) value));
            } else {
                map.put(key, value);
            }
        }
    }

    public static OrderDto create(
            Exchange exchange,
            Market market,
            String baseAsset,
            String quoteAsset,
            com.binance.api.client.domain.account.Order orderStatusResponse,
            List<Trade> trades,
            User authenticatedUser
    ) {

        FeeDto fee = FeeFactory.create(trades);
        Decimal price = Decimal.valueOf(orderStatusResponse.getPrice());
        Decimal originalQuantity = Decimal.valueOf(orderStatusResponse.getOrigQty());
        Decimal executedQuantity = Decimal.valueOf(orderStatusResponse.getExecutedQty());
        Double cumulativeQuoteQuantity = Double.valueOf(orderStatusResponse.getCummulativeQuoteQty());
        return OrderDto.builder()
                .exchange(exchange)
                .market(market)
                .baseAsset(baseAsset)
                .quoteAsset(quoteAsset)
                .simulation(false)
                .type(OrderType.valueOf(orderStatusResponse.getType().name()))
                .side(OrderSide.valueOf(orderStatusResponse.getSide().name()))
                .status(OrderStatus.valueOf(orderStatusResponse.getStatus().name()))
                .exchangeOrderId(orderStatusResponse.getOrderId().toString())
                .price(price)
                .originalQuantity(originalQuantity)
                .executedQuantity(executedQuantity)
                .cumulativeQuoteQuantity(cumulativeQuoteQuantity)
                .fee(fee)
                .leverage(1)
                .userId(authenticatedUser.getId())
                .build();
    }

    public static OrderDto create(Exchange exchange, String baseAsset, String quoteAsset, com.binance.api.client.domain.account.Order orderStatusResponse, Market market, User authenticatedUser) {
        Decimal price = Decimal.valueOf(orderStatusResponse.getPrice());
        Decimal originalQuantity = Decimal.valueOf(orderStatusResponse.getOrigQty());
        Decimal executedQuantity = Decimal.valueOf(orderStatusResponse.getExecutedQty());
        Double cumulativeQuoteQuantity = Double.valueOf(orderStatusResponse.getCummulativeQuoteQty());
        return OrderDto.builder()
                .type(OrderType.valueOf(orderStatusResponse.getType().name()))
                .side(OrderSide.valueOf(orderStatusResponse.getSide().name()))
                .baseAsset(baseAsset)
                .quoteAsset(quoteAsset)
                .exchange(exchange)
                .market(market)
                .simulation(false)
                .status(OrderStatus.valueOf(orderStatusResponse.getStatus().name()))
                .exchangeOrderId(orderStatusResponse.getOrderId().toString())
                .price(price)
                .originalQuantity(originalQuantity)
                .executedQuantity(executedQuantity)
                .cumulativeQuoteQuantity(cumulativeQuoteQuantity)
                .leverage(1)
                .userId(authenticatedUser.getId())
                .build();
    }

    public static Optional<OrderDto> create(Optional<Order> entityOpt) {
        if (entityOpt.isPresent()) {
            return Optional.of(create(entityOpt.get()));
        } else {
            return Optional.empty();
        }
    }

    public static OrderDto create(Order entity) {
        FeeDto feeDto = FeeFactory.create(entity);
        Decimal executedQuantity = entity.getExecutedQuantity();
        Decimal price = entity.getPrice();
        return OrderDto.builder()
                .id(entity.getId())
                .userId(entity.getUser().getId())
                .type(OrderType.valueOf(entity.getType().name()))
                .side(OrderSide.valueOf(entity.getSide().name()))
                .positionSide(entity.getPositionSide() != null ? PositionSide.valueOf(entity.getPositionSide().name()) : null)
                .market(Market.valueOf(entity.getMarket().name()))
                .baseAsset(entity.getBaseAsset())
                .quoteAsset(entity.getQuoteAsset())
                .exchange(Exchange.valueOf(entity.getExchange().name()))
                .simulation(entity.isSimulation())
                .status(OrderStatus.valueOf(entity.getStatus().name()))
                .exchangeOrderId(entity.getExchangeOrderId())
                .price(price)
                .originalQuantity(entity.getOriginalQuantity())
                .executedQuantity(executedQuantity)
                .fee(feeDto)
                .leverage(entity.getLeverage())
                .timeOfCreation(entity.getTimeOfCreation())
                .timeOfLastUpdate(entity.getTimeOfLastUpdate())
                .additionalInfos(entity.getAdditionalInfos())
                .tradingStrategy(TradingStrategyFactory.create(entity.getTradingStrategy()))
                .build();
    }

    public static Order create(OrderDto orderDto, User aAuthenticatedUser) {
        Decimal fee = null;
        String feeAsset = null;
        if (nonNull(orderDto.getFee())) {
            fee = orderDto.getFee().getQuantity();
            feeAsset = orderDto.getFee().getAsset();
        }

        Decimal price = orderDto.getPrice();
        Decimal originalQuantity = orderDto.getOriginalQuantity();
        Decimal executedQuantity = orderDto.getExecutedQuantity();

        Order.PositionSide positionSide = nonNull(orderDto.getPositionSide()) ? Order.PositionSide.valueOf(orderDto.getPositionSide().name()) : null;
        Integer leverage = nonNull(orderDto.getLeverage()) ? orderDto.getLeverage() : 1;
        return Order.builder()
                .id(orderDto.getId())
                .type(Order.Type.valueOf(orderDto.getType().name()))
                .side(Order.Side.valueOf(orderDto.getSide().name()))
                .simulation(orderDto.isSimulation())
                .positionSide(positionSide)
                .market(Order.Market.valueOf(orderDto.getMarket().name))
                .baseAsset(orderDto.getBaseAsset())
                .quoteAsset(orderDto.getQuoteAsset())
                .exchange(Order.Exchange.valueOf(orderDto.getExchange().name()))
                .status(Order.Status.valueOf(orderDto.getStatus().name()))
                .exchangeOrderId(orderDto.getExchangeOrderId())
                .price(price)
                .originalQuantity(originalQuantity)
                .executedQuantity(executedQuantity)
                .timeOfCreation(orderDto.getTimeOfCreation())
                .timeOfLastUpdate(orderDto.getTimeOfLastUpdate())
                .rowDate(orderDto.getTimeOfLastUpdate())
                .fee(fee)
                .feeAsset(feeAsset)
                .leverage(leverage)
                .user(aAuthenticatedUser)
                .tradingStrategy(TradingStrategyFactory.create(orderDto.getTradingStrategy()))
                .additionalInfos(orderDto.getAdditionalInfos())
                .build();
    }


    public static Order create(OrderDto orderDto, Date dateOfCreation, User authenticatedUser, TradingStrategyDto tradingStrategyDto) {
        TradingStrategy tradingStrategy = TradingStrategyFactory.create(tradingStrategyDto);
        Decimal fee = null;
        String feeAsset = null;
        if (nonNull(orderDto.getFee())) {
            fee = orderDto.getFee().getQuantity();
            feeAsset = orderDto.getFee().getAsset();
        }

        Decimal price = orderDto.getPrice();
        Decimal originalQuantity = orderDto.getOriginalQuantity();
        Decimal executedQuantity = orderDto.getExecutedQuantity();

        Order.PositionSide positionSide = nonNull(orderDto.getPositionSide()) ? Order.PositionSide.valueOf(orderDto.getPositionSide().name()) : null;
        Integer leverage = nonNull(orderDto.getLeverage()) ? orderDto.getLeverage() : 1;
        return Order.builder()
                .id(orderDto.getId())
                .type(Order.Type.valueOf(orderDto.getType().name()))
                .side(Order.Side.valueOf(orderDto.getSide().name()))
                .simulation(orderDto.isSimulation())
                .positionSide(positionSide)
                .market(Order.Market.valueOf(orderDto.getMarket().name))
                .baseAsset(orderDto.getBaseAsset())
                .quoteAsset(orderDto.getQuoteAsset())
                .exchange(Order.Exchange.valueOf(orderDto.getExchange().name()))
                .status(Order.Status.valueOf(orderDto.getStatus().name()))
                .exchangeOrderId(orderDto.getExchangeOrderId())
                .price(price)
                .originalQuantity(originalQuantity)
                .executedQuantity(executedQuantity)
                .timeOfCreation(dateOfCreation)
                .timeOfLastUpdate(dateOfCreation)
                .fee(fee)
                .feeAsset(feeAsset)
                .leverage(leverage)
                .user(authenticatedUser)
                .tradingStrategy(tradingStrategy)
                .additionalInfos(orderDto.getAdditionalInfos())
                .build();
    }


    public static Order createCloseCloseOrder(OrderDto order, SwapTpslHisordersResponse.DataBean.OrdersBean submittedHxtOrder) {
        return createCloseCloseOrder(
                order,
                submittedHxtOrder.getOrderIdStr(),
                submittedHxtOrder.getTriggerPrice(),
                submittedHxtOrder.getUpdateTime(),
                submittedHxtOrder
        );
    }

    public static Order createCloseCloseOrder(
            OrderDto order,
            String exchangeOrderId,
            BigDecimal triggerPrice,
            Long updateTime,
            Object additionalInfoSource
    ) {
        Gson gson = new Gson();
        Type type = new TypeToken<Map<String, Object>>() {
        }.getType();

        return Order.builder()
                .tradingStrategy(TradingStrategyFactory.create(order.getTradingStrategy()))
                .exchange(Order.Exchange.valueOf(order.getExchange().name()))
                .market(Order.Market.valueOf(order.getMarket().name()))
                .baseAsset(order.getBaseAsset())
                .quoteAsset(order.getQuoteAsset())
                .type(MARKET)
                .side(SELL)
                .positionSide(nonNull(order.getPositionSide()) ?
                        Order.PositionSide.valueOf(order.getPositionSide().name()) : null)
                .simulation(order.isSimulation())
                .status(Order.Status.FILLED)
                .exchangeOrderId(exchangeOrderId)
                .price(Decimal.valueOf(triggerPrice))
                .originalQuantity(order.getOriginalQuantity())
                .executedQuantity(order.getExecutedQuantity())
                // TODO: fee reali
                .fee(order.getFee().getQuantity())
                .feeAsset(order.getFee().getAsset())
                .timeOfCreation(DateUtils.convertToUtcDate(updateTime))
                .timeOfLastUpdate(DateUtils.convertToUtcDate(updateTime))
                .leverage(order.getLeverage())
                .user(User.builder().id(order.getUserId()).build())
                .additionalInfos(gson.fromJson(gson.toJson(additionalInfoSource), type))
                .build();
    }

}
