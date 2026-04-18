package com.cosmicdeflation.cryptogenerator.utils;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.ExchangeApiException;
import com.cosmicdeflation.cryptogenerator.factory.OrderFactory;
import com.cosmicdeflation.cryptogenerator.factory.TradingStrategyFactory;
import com.cosmicdeflation.cryptogenerator.repository.OrderRepository;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.service.IterationService;
import com.huobi.api.response.trade.SwapTpslHisordersResponse;
import lombok.extern.log4j.Log4j2;

import java.util.*;

import static com.cosmicdeflation.cryptogenerator.dto.PositionSide.LONG;
import static com.cosmicdeflation.cryptogenerator.exchange.impl.SimulatedUsdtMarginApi.CLOSE_ORDER_STR_ID;
import static com.cosmicdeflation.cryptogenerator.utils.IntervalUtils.DEFAULT_INTERVAL_TYPE;

@Log4j2
public class LiquidationUtil {

    public static OrderDto updateLiquidationByMargin(OrderDto order, List<CandleStickDto> candleSticks, OrderRepository orderRepository) {

        if (order.hasBeenLiquidated()) {
            return order;
        }
        Integer leverage = Optional.ofNullable(toInteger(order.getAdditionalInfos().get("leverage"))).orElse(1);
        Decimal tradeTurnover = Optional.ofNullable(toDecimal(order.getAdditionalInfos().get("tradeTurnover")))
                .orElse(Decimal.ZERO);

        boolean isLongPosition = order.getPositionSide() == null || order.getPositionSide().equals(LONG);
        for (CandleStickDto candleStick : getOrderedCandleSticks(candleSticks)) {
            Decimal candleLow = Optional.ofNullable(candleStick.getLow()).orElse(candleStick.getClose());
            Decimal candleHigh = Optional.ofNullable(candleStick.getHigh()).orElse(candleStick.getClose());
            if (candleLow == null || candleHigh == null) {
                continue;
            }

            Decimal adversePrice = isLongPosition ? candleLow : candleHigh;
            Decimal pnl = isLongPosition
                    ? adversePrice.subtract(order.getPrice()).multiply(order.getExecutedQuantity())
                    : order.getPrice().subtract(adversePrice).multiply(order.getExecutedQuantity());

            if (pnl.compareTo(Decimal.ZERO) < 0) {
                Decimal loss = pnl.abs();
                if (leverage > 0 && loss.compareTo(tradeTurnover.divide(Decimal.valueOf(leverage))) > 0) {
                    order.setStatus(OrderStatus.LIQUIDATED);
                    String closeOrderId = order.getExchangeOrderId() + "-close-liquidation";
                    SwapTpslHisordersResponse.DataBean.OrdersBean fakeClosingOrderFromExchange =
                            buildFakeClosingOrderFromExchange(closeOrderId, adversePrice, "LIQUIDATION");
                    Date triggerDate = resolveTriggerDate(candleStick);
                    OrderDto closeOrderContext = order.toBuilder()
                            .timeOfCreation(triggerDate)
                            .timeOfLastUpdate(triggerDate)
                            .build();
                    Order closedOrder = orderRepository.save(OrderFactory.createCloseCloseOrder(closeOrderContext, fakeClosingOrderFromExchange));
                    Map<String, Object> additionalInfos = Optional.ofNullable(order.getAdditionalInfos()).orElseGet(HashMap::new);
                    order.setAdditionalInfos(additionalInfos);
                    order.getAdditionalInfos().put(CLOSE_ORDER_STR_ID, closedOrder.getId() + "");
                    return order;
                }
            }
        }
        return order;
    }


    private static Integer toInteger(Object value) {
        if (value instanceof Integer intValue) {
            return intValue;
        }
        if (value instanceof Number numberValue) {
            return numberValue.intValue();
        }
        if (value instanceof String stringValue && !stringValue.isBlank()) {
            return Integer.valueOf(stringValue);
        }
        return null;
    }


    public static SwapTpslHisordersResponse.DataBean.OrdersBean buildFakeClosingOrderFromExchange(
            String closeOrderId,
            Decimal triggerPrice,
            String reason
    ) {
        return SwapTpslHisordersResponse.DataBean.OrdersBean
                .builder()
                .orderIdStr(closeOrderId)
                .triggerPrice(triggerPrice.bigDecimalValue())
                .status(4)
                .tpslOrderType(reason)
                .build();
    }

    public static List<CandleStickDto> getOrderedCandleSticks(List<CandleStickDto> candleSticks) {
        return candleSticks.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(c -> resolveTriggerDate(c)))
                .toList();
    }

    public static Date resolveTriggerDate(CandleStickDto candleStick) {
        if (candleStick.getCloseTime() != null) {
            return candleStick.getCloseTime();
        }
        if (candleStick.getOpenTime() != null) {
            return candleStick.getOpenTime();
        }
        return getNormalizedUtcNow();
    }

    public static Decimal toDecimal(Object value) {
        if (value instanceof Decimal decimalValue) {
            return decimalValue;
        }
        if (value instanceof Number numberValue) {
            return Decimal.valueOf(numberValue.doubleValue());
        }
        if (value instanceof String stringValue && !stringValue.isBlank()) {
            return Decimal.valueOf(stringValue);
        }
        return null;
    }

    public static Date getNormalizedUtcNow() {
        return getNormalizedDate(DateUtils.getUtcNow());
    }

    public static Date getNormalizedDate(Date date) {
        return IntervalUtils.normalizeDateByIntervalType(
                NormalizationRule.builder()
                        .type(NormalizationRule.Type.FLOOR_FIXED)
                        .unit(NormalizationRule.Unit.MINUTES)
                        .multiple(1)
                        .offsetHours(0)
                        .build(),
                date,
                DEFAULT_INTERVAL_TYPE
        );
    }

    public static List<CandleStickDto> getCandleForUpdateLiquidationOrTpSl(OrderDto orderDto, IterationService iterationService, CandleStickService candleStickService) throws ExchangeApiException {
        TradingStrategy tradingStrategy = TradingStrategyFactory.create(orderDto.getTradingStrategy());
        Date fromDate = getNormalizedDate(orderDto.getTimeOfLastUpdate());
        Date toDate = tradingStrategy != null
                ? iterationService.getLastIterationDate(tradingStrategy)
                : getNormalizedUtcNow();

        String baseAsset = tradingStrategy != null ? tradingStrategy.getBaseAsset() : orderDto.getBaseAsset();
        String quoteAsset = tradingStrategy != null ? tradingStrategy.getQuoteAsset() : orderDto.getQuoteAsset();
        Exchange exchange = tradingStrategy != null
                ? Exchange.valueOf(tradingStrategy.getExchange())
                : Exchange.valueOf(orderDto.getExchange().name());
        Market market = Market.valueOf(orderDto.getMarket().name());
        IntervalType intervalType = tradingStrategy != null ? tradingStrategy.getIntervalType() : DEFAULT_INTERVAL_TYPE;
        List<CandleStickDto> candleSticks;
        if (fromDate.compareTo(toDate) == 0) {
            try {
                candleSticks = List.of(
                        candleStickService.getCandleStick(fromDate, baseAsset, quoteAsset, exchange, market, intervalType)
                                .orElseThrow(() -> new ExchangeApiException(String.format(
                                        "Candlestick not found. Params -> toDate=%s, baseAsset=%s, quoteAsset=%s, exchange=%s, market=%s, intervalType=%s",
                                        fromDate,
                                        baseAsset,
                                        quoteAsset,
                                        exchange,
                                        market,
                                        intervalType
                                )))
                );
            } catch (AssetServiceException e) {
                throw new ExchangeApiException(String.format(
                        "Can't retrieve single candlestick . Params -> fromDate=%s | toDate=%s | baseAsset=%s | quoteAsset=%s | exchange=%s | market=%s | intervalType=%s",
                        fromDate,
                        toDate,
                        baseAsset,
                        quoteAsset,
                        exchange,
                        market,
                        intervalType
                ), e);
            }
        } else if (fromDate.compareTo(toDate) < 0) {
            try {
                candleSticks = candleStickService.getCandleSticks(fromDate, toDate, baseAsset, quoteAsset, exchange, market, intervalType);
            } catch (AssetServiceException e) {
                throw new ExchangeApiException(String.format(
                        "Can't retirece Candlesticks . Params -> fromDate=%s | toDate=%s | baseAsset=%s | quoteAsset=%s | exchange=%s | market=%s | intervalType=%s",
                        fromDate,
                        toDate,
                        baseAsset,
                        quoteAsset,
                        exchange,
                        market,
                        intervalType
                ), e);
            }

            if (candleSticks == null || candleSticks.isEmpty()) {
                throw new ExchangeApiException(String.format(
                        "Candlestick not found. Params -> fromDate=%s | toDate=%s | baseAsset=%s | quoteAsset=%s | exchange=%s | market=%s | intervalType=%s",
                        fromDate,
                        toDate,
                        baseAsset,
                        quoteAsset,
                        exchange,
                        market,
                        intervalType
                ));
            }
        } else {
            candleSticks = List.of();
        }
        return candleSticks;
    }

    public static Decimal resolveOrderPrice(CreateNewOrder orderRequest, CandleStickService candleStickService) throws ExchangeApiException {
        if (orderRequest.getPrice() != null) {
            return orderRequest.getPrice();
        } else {
            return getCandleClosePrice(
                    candleStickService,
                    getNormalizedUtcNow(),
                    orderRequest.getBaseAsset(),
                    orderRequest.getQuoteAsset(),
                    orderRequest.getExchange(),
                    orderRequest.getMarket(),
                    DEFAULT_INTERVAL_TYPE
            );
        }
    }

    private static Decimal getCandleClosePrice(
            CandleStickService candleStickService,
            Date toDate,
            String baseAsset,
            String quoteAsset,
            Exchange exchange,
            Market market,
            IntervalType intervalType
    ) throws ExchangeApiException {
        try {
            return candleStickService.getCandleStick(
                            toDate,
                            baseAsset,
                            quoteAsset,
                            exchange,
                            market,
                            intervalType
                    )
                    .map(CandleStickDto::getClose)
                    .orElseThrow(() -> new ExchangeApiException(String.format(
                            "Candlestick not found. Params -> toDate=%s, baseAsset=%s, quoteAsset=%s, exchange=%s, market=%s, intervalType=%s",
                            toDate,
                            baseAsset,
                            quoteAsset,
                            exchange,
                            market,
                            intervalType
                    )));
        } catch (AssetServiceException e) {
            log.error("Can't retrieve candlestick close price.");
            throw new ExchangeApiException(String.format(
                    "Can't retrieve candlestick close price: %s. Params -> toDate=%s, baseAsset=%s, quoteAsset=%s, exchange=%s, market=%s, intervalType=%s",
                    e.getMessage(),
                    toDate,
                    baseAsset,
                    quoteAsset,
                    exchange,
                    market,
                    intervalType
            ), e);
        }
    }

}
