package com.cosmicdeflation.cryptogenerator.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class OrderDto {

    Integer id;
    Integer userId;
    OrderType type;
    OrderSide side;
    PositionSide positionSide;
    String baseAsset;
    String quoteAsset;
    Exchange exchange;
    OrderStatus status;
    String exchangeOrderId;
    Decimal price;
    Decimal originalQuantity;
    Decimal executedQuantity;
    Double cumulativeQuoteQuantity;
    TradingStrategyDto tradingStrategy;
    Market market;
    boolean simulation;
    Integer leverage;
    FeeDto fee;
    private Date timeOfCreation;
    private Date timeOfLastUpdate;
    Map<String, Object> additionalInfos;

    static List<OrderStatus> LIQUIDATED_STATUS_LIST = Arrays.asList(OrderStatus.LIQUIDATED,
            OrderStatus.PARTIALLY_LIQUIDATED);

    static List<OrderStatus> FILLED_STATUS_LIST = Arrays.asList(OrderStatus.FILLED, OrderStatus.FILLED_BY_TPSL);

    public boolean hasBeenClosed() {
        return Stream.concat(
                FILLED_STATUS_LIST.stream(),
                LIQUIDATED_STATUS_LIST.stream()
        ).anyMatch(status::equals);
    }

    public boolean hasBeenProfitAndLossReady() {
        return Stream.of(
                        FILLED_STATUS_LIST.stream(),
                        LIQUIDATED_STATUS_LIST.stream(),
                        Stream.of(OrderStatus.PARTIALLY_FILLED, OrderStatus.FILLED_WITH_OPENED_POSITION, OrderStatus.FILLED_WITH_TPSL_PENDING)
                ).flatMap(Function.identity())
                .anyMatch(status::equals);
    }

    public boolean hasBeenLiquidated() {
        return LIQUIDATED_STATUS_LIST.contains(status);
    }

    public boolean hasBeenCancelledOrRejected() {
        return Arrays.asList(OrderStatus.CANCELED, OrderStatus.EXPIRED, OrderStatus.REJECTED).contains(status);
    }

    @JsonIgnore
    public Decimal getFeeQuantity() {
        return fee.getQuantity();
    }

    @JsonIgnore
    public String getFeeAsset() {
        return fee.getAsset();
    }

    public static Predicate<OrderDto> isUsdtM = order -> order.getMarket() == Market.USDT_M;

    public static Predicate<OrderDto> isSpot = order -> order.getMarket() == Market.SPOT;
    public static Predicate<OrderDto> isBuyOrder = order -> order.getSide() == OrderSide.BUY;
    public static Predicate<OrderDto> isSellOrder = order -> order.getSide() == OrderSide.SELL;

    public static Predicate<OrderDto> isShort = order -> order.getPositionSide() == PositionSide.SHORT;

    public static Predicate<OrderDto> isLong = order -> order.getPositionSide() == PositionSide.LONG;

    public static Predicate<OrderDto> isPositionSideNull = order -> order.getPositionSide() == null;

    public static Predicate<OrderDto> isProfitAndLossReady = OrderDto::hasBeenProfitAndLossReady;

    public static Predicate<OrderDto> isClosed = OrderDto::hasBeenClosed;

    public static Predicate<OrderDto> timeOfLastUpdateIsAfter(Date date) {
        return o -> o.getTimeOfLastUpdate().compareTo(date) > 0;
    }

    public static Predicate<OrderDto> timeOfCreationIsOrAfter(Date date) {
        return o -> o.getTimeOfCreation().compareTo(date) >= 0;
    }

    public static Predicate<OrderDto> timeOfLastUpdateIs(Date date) {
        return o -> o.getTimeOfLastUpdate().compareTo(date) == 0;
    }

    public static Predicate<OrderDto> timeOfCreationIsBefore(Date date) {
        return o -> o.getTimeOfCreation().compareTo(date) < 0;
    }


    public static Predicate<OrderDto> timeOfLastUpdateIsBefore(Date date) {
        return o -> o.getTimeOfLastUpdate().compareTo(date) < 0;
    }

    public static Predicate<OrderDto> timeOfLastUpdateIsBetween(Date start, Date end) {
        return timeOfLastUpdateIs(start).and(timeOfLastUpdateIsBefore(end));
    }

    public static Predicate<OrderDto> timeOfCreationIsBetween(Date start, Date end) {
        return timeOfCreationIsOrAfter(start).and(timeOfCreationIsBefore(end));
    }

}
