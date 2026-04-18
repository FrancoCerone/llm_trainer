package com.cosmicdeflation.cryptogenerator.exchange.impl;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.Order.Status;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.OrderNotFoundException;
import com.cosmicdeflation.cryptogenerator.exchange.SpotApi;
import com.cosmicdeflation.cryptogenerator.factory.OrderFactory;
import com.cosmicdeflation.cryptogenerator.repository.OrderRepository;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.service.IterationService;
import lombok.extern.log4j.Log4j2;
import org.springframework.util.Assert;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Log4j2
public class SimulatedSpotApi implements SpotApi {

    SpotApi spotApi;
    OrderRepository orderRepository;
    IterationService iterationService;
    CandleStickService candleStickService;

    public SimulatedSpotApi(
            SpotApi spotApi,
            OrderRepository orderRepository,
            CandleStickService candleStickService,
            IterationService iterationService
    ) {
        this.spotApi = spotApi;
        this.orderRepository = orderRepository;
        this.iterationService = iterationService;
        this.candleStickService = candleStickService;
    }

    @Override
    public OrderDto newOrder(CreateNewOrder request) {
        Long randomOrderId = (long) (Math.random() * 10000000);
        OrderDto orderDto = OrderDto.builder()
                .type(request.getType())
                .side(request.getOrderSide())
                .positionSide(request.getPositionSide())
                .baseAsset(request.getBaseAsset())
                .quoteAsset(request.getQuoteAsset())
                .exchange(request.getExchange())
                .status(OrderStatus.NEW)
                .exchangeOrderId(randomOrderId.toString())
                .price(request.getPrice())
                .originalQuantity(request.getQuantity())
                .executedQuantity(request.getQuantity())
                .market(request.getMarket())
                .build();
        if (request.getType() == OrderType.MARKET) {


            Decimal fee = orderDto.getExecutedQuantity().
                    multiply(orderDto.getPrice())
                    .multiply(getSpotTradingFee(orderDto.getBaseAsset(), orderDto.getQuoteAsset()));
            String feeAsset = orderDto.getQuoteAsset();
            FeeDto feeDto = FeeDto.builder()
                    .quantity(fee)
                    .asset(feeAsset)
                    .build();
            orderDto.setFee(feeDto);
            orderDto.setStatus(OrderStatus.FILLED);
        }
        return orderDto;
    }

    @Override
    public OrderDto getOrder(String baseAsset, String quoteAsset, Long exchangeOrderId) throws ExchangeApiException {

        Order order = orderRepository.findFirstByExchangeOrderId(exchangeOrderId.toString())
                .orElseThrow(() -> new OrderNotFoundException(exchangeOrderId));

        boolean validStatusAndType = order.getStatus() != Order.Status.NEW || order.getType() != Order.Type.MARKET;
        Assert.state(validStatusAndType, "Shouldn't exist an order with type MARKET and state NEW");

        List<Order.Status> finalStatusList = Arrays.asList(
                Order.Status.EXPIRED,
                Order.Status.FILLED,
                Order.Status.CANCELED,
                Order.Status.REJECTED
        );
        if (finalStatusList.contains(order.getStatus())) {
            return OrderFactory.create(order);
        }

        TradingStrategy tradingStrategy = order.getTradingStrategy();

        Date candleStickDate = iterationService.getLastIterationDate(tradingStrategy);

        OrderDto orderDto = OrderFactory.create(order);
        Optional<CandleStickDto> candleStickOpt = Optional.empty();
        try {
            //@todo gestire il fatto che potrebbe non esserci la candlestick
            candleStickOpt = candleStickService.getCandleStick(
                    candleStickDate,
                    tradingStrategy.getBaseAsset(),
                    tradingStrategy.getQuoteAsset(),
                    Exchange.valueOf(tradingStrategy.getExchange()),
                    Market.valueOf(order.getMarket().name()),
                    tradingStrategy.getIntervalType()
            );
        } catch (AssetServiceException e) {
            log.error(
                    "Can't retrieve candlestick to getOrder. Params -> candleStickDate={} baseAsset={} quoteAsset={} exchange={} market={} intervalType={}",
                    candleStickDate,
                    tradingStrategy.getBaseAsset(),
                    tradingStrategy.getQuoteAsset(),
                    tradingStrategy.getExchange(),
                    order.getMarket(),
                    tradingStrategy.getIntervalType(),
                    e
            );

            throw new ExchangeApiException(String.format(
                    "Can't retrieve candlestick to getOrder %s. Params -> candleStickDate=%s, baseAsset=%s, quoteAsset=%s, exchange=%s, market=%s, intervalType=%s",
                    order,
                    candleStickDate,
                    tradingStrategy.getBaseAsset(),
                    tradingStrategy.getQuoteAsset(),
                    tradingStrategy.getExchange(),
                    order.getMarket(),
                    tradingStrategy.getIntervalType()
            ), e);
        }

        if (candleStickOpt.isEmpty()) {
            throw new ExchangeApiException(String.format(
                    "Candlestick not found. Params -> candleStickDate=%s, baseAsset=%s, quoteAsset=%s, exchange=%s, market=%s, intervalType=%s",
                    candleStickDate,
                    tradingStrategy.getBaseAsset(),
                    tradingStrategy.getQuoteAsset(),
                    tradingStrategy.getExchange(),
                    order.getMarket(),
                    tradingStrategy.getIntervalType()
            ));
        } else {
            CandleStickDto candleStick = candleStickOpt.get();
            //qui siamo sempre a limit
            if (order.getSide() == Order.Side.SELL) {
                Decimal highPrice = candleStick.getHigh();
                if (highPrice.greaterOrEqualTo(order.getPrice())) {
                    orderDto.setStatus(OrderStatus.FILLED);
                    orderDto.setExecutedQuantity(order.getOriginalQuantity());
                    Decimal fee = orderDto.getExecutedQuantity().
                            multiply(order.getPrice())
                            .multiply(getSpotTradingFee(baseAsset, quoteAsset));
                    String feeAsset = order.getQuoteAsset();
                    FeeDto feeDto = FeeDto.builder()
                            .quantity(fee)
                            .asset(feeAsset)
                            .build();
                    orderDto.setFee(feeDto);
                }
            } else if (order.getSide() == Order.Side.BUY) {

                Decimal lowPrice = candleStick.getLow();
                if (lowPrice.lessOrEqualTo(order.getPrice())) {
                    orderDto.setStatus(OrderStatus.FILLED);
                    orderDto.setExecutedQuantity(order.getOriginalQuantity());

                    Decimal fee = orderDto.getExecutedQuantity()
                            .multiply(getSpotTradingFee(baseAsset, quoteAsset));
                    String feeAsset = order.getBaseAsset();
                    FeeDto feeDto = FeeDto.builder()
                            .quantity(fee)
                            .asset(feeAsset)
                            .build();
                    orderDto.setFee(feeDto);
                }
            }
            return orderDto;
        }

    }

    @Override
    public OrderDto cancelOrder(String baseAsset, String quoteAsset, Long exchangeOrderId) {
        Order order = orderRepository.findFirstByExchangeOrderId(exchangeOrderId.toString())
                .orElseThrow(() -> new OrderNotFoundException(exchangeOrderId));

        order.setStatus(Status.CANCELED);

        return OrderFactory.create(order);
    }

    @Override
    public Decimal getSpotTradingFee(String baseAsset, String quoteAsset) {
        return Decimal.valueOf(0.001);
    }

    @Override
    public Exchange getType() {
        return spotApi.getType();
    }
}
