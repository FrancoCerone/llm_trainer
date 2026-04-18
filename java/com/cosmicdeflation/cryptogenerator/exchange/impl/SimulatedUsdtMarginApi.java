package com.cosmicdeflation.cryptogenerator.exchange.impl;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateTPSLRequest;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.exception.OrderNotFoundException;
import com.cosmicdeflation.cryptogenerator.exchange.UsdtMarginApi;
import com.cosmicdeflation.cryptogenerator.factory.OrderFactory;
import com.cosmicdeflation.cryptogenerator.repository.OrderRepository;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.service.IterationService;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.cosmicdeflation.cryptogenerator.utils.LiquidationUtil;
import com.huobi.api.response.trade.SwapTpslHisordersResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.util.Assert;

import java.util.*;

import static com.cosmicdeflation.cryptogenerator.exchange.impl.HuobiUsdtMarginApi.CLOSE_TPLS_ORDER_STR_ID;
import static com.cosmicdeflation.cryptogenerator.exchange.impl.HuobiUsdtMarginApi.TPSL_OPEN_ORDER_EXCHANGE_STRING_IDS;
import static com.cosmicdeflation.cryptogenerator.utils.LiquidationUtil.*;

@Log4j2
public class SimulatedUsdtMarginApi implements UsdtMarginApi {

    private static final String TAKE_PROFIT_PRICE_KEY = "takeProfitPrice";
    private static final String STOP_LOSS_PRICE_KEY = "stopLossPrice";
    public static final String CLOSE_ORDER_STR_ID = "closeOrderStrId";


    private UsdtMarginApi usdtMarginApi;

    private OrderRepository orderRepository;

    private IterationService iterationService;

    private CandleStickService candleStickService;


    public SimulatedUsdtMarginApi(UsdtMarginApi usdtMarginApi, OrderRepository orderRepository, IterationService iterationService, CandleStickService candleStickService) {
        this.usdtMarginApi = usdtMarginApi;
        this.orderRepository = orderRepository;
        this.iterationService = iterationService;
        this.candleStickService = candleStickService;
    }

    @Override
    public OrderDto openPosition(CreateNewOrder request) throws ExchangeApiException {
        return createSimulatedOrder(request);
    }

    @Override
    public OrderDto closePosition(CreateNewOrder orderRequest) throws ExchangeApiException {
        return createSimulatedOrder(orderRequest);
    }


    private OrderDto createSimulatedOrder(CreateNewOrder orderRequest) throws ExchangeApiException {
        Decimal executionPrice = resolveOrderPrice(orderRequest, candleStickService);
        Long randomOrderId = (long) (Math.random() * 10_000_000);
        OrderDto orderDto = OrderDto.builder()
                .type(orderRequest.getType())
                .side(orderRequest.getOrderSide())
                .positionSide(orderRequest.getPositionSide())
                .baseAsset(orderRequest.getBaseAsset())
                .quoteAsset(orderRequest.getQuoteAsset())
                .exchange(orderRequest.getExchange())
                .status(OrderStatus.NEW)
                .exchangeOrderId(randomOrderId.toString())
                .price(executionPrice)
                .originalQuantity(orderRequest.getQuantity())
                .executedQuantity(orderRequest.getQuantity())
                .market(orderRequest.getMarket())
                .leverage(orderRequest.getLeverRate())
                .build();
        if (orderRequest.getType() == OrderType.MARKET && orderRequest.getOrderSide() == OrderSide.BUY) {
            // Per adesso facciamo che l'ordine a MARKET lo consideriamo FILLATO
            //  TODO: valutare una implementazione più precisa
            orderDto.setStatus(OrderStatus.FILLED_WITH_OPENED_POSITION);
        } else {
            orderDto.setStatus(OrderStatus.FILLED);
        }
        Decimal tradingFeeRate = getTradingFeeRate(orderRequest.getBaseAsset(), orderRequest.getQuoteAsset(), orderRequest.getType());

        //Transaction Fees = Filled quantity (cont) * Contract face value * Transaction price * Fee rate
        Decimal feeVale = getFeeVale(orderRequest, executionPrice, tradingFeeRate);
        FeeDto feeDto = FeeDto.builder()
                .quantity(feeVale)
                .asset(orderRequest.getQuoteAsset())
                .build();
        orderDto.setFee(feeDto);
        orderDto.setAdditionalInfos(buildSimulatedAdditionalInfos(orderRequest, orderDto));
        return orderDto;
    }

    private Map<String, Object> buildSimulatedAdditionalInfos(CreateNewOrder orderRequest,
                                                              OrderDto orderDto) {

        Map<String, Object> map = new HashMap<>();
        map.put("tradeVolume", orderRequest.getQuantity().multiply(Decimal.valueOf(orderRequest.getLeverRate())));
        map.put("symbol", orderRequest.getBaseAsset());
        map.put("contractCode", orderRequest.getBaseAsset() + "-" + orderRequest.getQuoteAsset());
        map.put("clientOrderId", orderDto.getExchangeOrderId());
        map.put("orderSource", "simulation");
        map.put("tradePartition", orderRequest.getQuoteAsset());
        map.put("tradeTurnover",
                orderDto.getExecutedQuantity().multiply(orderDto.getPrice()));
        map.put("tradeAvgPrice", orderDto.getPrice());
        map.put("directionRaw", orderRequest.getOrderSide().name());
        map.put("offset", orderRequest.getOrderSide() == OrderSide.BUY ? "open" : "close");
        map.put("orderPriceType",
                orderRequest.getType() == OrderType.MARKET ? "opponent" : "limit");
        map.put("liquidationType", 0);
        map.put("leverage", Decimal.valueOf(orderRequest.getLeverRate()));
        map.put("marginAsset", orderRequest.getQuoteAsset());
        map.put("marginFrozen", Decimal.ZERO);
        map.put("marginMode", "isolated");
        map.put("marginAccount", orderRequest.getBaseAsset() + "-" + orderRequest.getQuoteAsset());

        return map;
    }


    private Decimal getFeeVale(CreateNewOrder orderRequest, Decimal price, Decimal tradingFeeRate) {
        return orderRequest.getQuantity().multiply(price).multiply(tradingFeeRate);
    }


    @Override
    public OrderDto getPositionStatus(OrderDto orderDto) throws ExchangeApiException {
        Order order = orderRepository.findById(orderDto.getId())
                .orElseThrow(() -> new OrderNotFoundException(orderDto.getId()));

        boolean validStatusAndType = order.getStatus() != Order.Status.NEW || order.getType() != Order.Type.MARKET;
        Assert.state(validStatusAndType, "Shouldn't exist an order with type MARKET and state NEW");

        if (order.hasBeenClosed()) {
            return orderDto;
        }

        List<CandleStickDto> candleSticks = LiquidationUtil.getCandleForUpdateLiquidationOrTpSl(orderDto, iterationService, candleStickService);
        updateStatusByTPSL(orderDto, candleSticks);

        if (!OrderStatus.FILLED_BY_TPSL.equals(orderDto.getStatus())) {
            updateLiquidationByMargin(orderDto, candleSticks, orderRepository);
        }
        return orderDto;

    }


    private void updateStatusByTPSL(OrderDto orderDto, List<CandleStickDto> candleSticks) {
        Map<String, Object> additionalInfos = Optional.ofNullable(orderDto.getAdditionalInfos())
                .orElseGet(HashMap::new);
        orderDto.setAdditionalInfos(additionalInfos);

        Decimal takeProfitPrice = toDecimal(additionalInfos.get(TAKE_PROFIT_PRICE_KEY));
        Decimal stopLossPrice = toDecimal(additionalInfos.get(STOP_LOSS_PRICE_KEY));
        boolean hasTpOrSl = Objects.nonNull(takeProfitPrice) || Objects.nonNull(stopLossPrice);

        if (!hasTpOrSl) {
            return;
        }

        List<String> tpslOrderIds = List.of(
                orderDto.getExchangeOrderId() + "-tp",
                orderDto.getExchangeOrderId() + "-sl"
        );
        additionalInfos.putIfAbsent(TPSL_OPEN_ORDER_EXCHANGE_STRING_IDS, tpslOrderIds);

        boolean isLongPosition = PositionSide.LONG.equals(orderDto.getPositionSide());

        for (CandleStickDto candleStick : getOrderedCandleSticks(candleSticks)) {
            Decimal candleLow = Optional.ofNullable(candleStick.getLow()).orElse(candleStick.getClose());
            Decimal candleHigh = Optional.ofNullable(candleStick.getHigh()).orElse(candleStick.getClose());
            if (candleLow == null || candleHigh == null) {
                continue;
            }

            boolean tpReached = isLongPosition
                    ? (Objects.nonNull(takeProfitPrice) && candleHigh.greaterOrEqualTo(takeProfitPrice))
                    : (Objects.nonNull(takeProfitPrice) && candleLow.lessOrEqualTo(takeProfitPrice));
            boolean slReached = isLongPosition
                    ? (Objects.nonNull(stopLossPrice) && candleLow.lessOrEqualTo(stopLossPrice))
                    : (Objects.nonNull(stopLossPrice) && candleHigh.greaterOrEqualTo(stopLossPrice));

            if (tpReached || slReached) {
                orderDto.setStatus(OrderStatus.FILLED_BY_TPSL);
                String suffix = slReached ? "sl" : "tp";
                Decimal closePrice = slReached
                        ? Optional.ofNullable(stopLossPrice).orElse(candleLow)
                        : Optional.ofNullable(takeProfitPrice).orElse(candleHigh);
                Date triggerDate = resolveTriggerDate(candleStick);
                String closeOrderId = orderDto.getExchangeOrderId() + "-close-" + suffix;
                SwapTpslHisordersResponse.DataBean.OrdersBean fakeClosingOrderFromExchange =
                        buildFakeClosingOrderFromExchange(closeOrderId, closePrice, "TPSL_" + suffix.toUpperCase());
                fakeClosingOrderFromExchange.setUpdateTime(DateUtils.convertToTimeLong(triggerDate));

                Order closedOrder = orderRepository.save(OrderFactory.createCloseCloseOrder(orderDto, fakeClosingOrderFromExchange));
                additionalInfos.put(CLOSE_TPLS_ORDER_STR_ID, closedOrder.getExchangeOrderId());
                additionalInfos.put(CLOSE_ORDER_STR_ID, closedOrder.getId() + "");
                return;
            }
        }

        orderDto.setStatus(OrderStatus.FILLED_WITH_TPSL_PENDING);
    }


    @Override
    public Decimal getTradingFeeRate(String baseAsset, String quoteAsset, OrderType orderType) {
        return usdtMarginApi.getTradingFeeRate(baseAsset, quoteAsset, orderType);
    }

    @Override
    public OrderDto createTPSL(OrderDto order, UpdateTPSLRequest request) {
        Assert.notNull(order, "Order cannot be null");
        Assert.notNull(request, "UpdateTPSLRequest cannot be null");

        Map<String, Object> additionalInfos = Optional.ofNullable(order.getAdditionalInfos())
                .orElseGet(HashMap::new);
        order.setAdditionalInfos(additionalInfos);

        additionalInfos.put(TAKE_PROFIT_PRICE_KEY, request.getTakeProfitPrice());
        additionalInfos.put(STOP_LOSS_PRICE_KEY, request.getStopLossPrice());
        additionalInfos.put(TPSL_OPEN_ORDER_EXCHANGE_STRING_IDS, List.of(
                order.getExchangeOrderId() + "-tp",
                order.getExchangeOrderId() + "-sl"
        ));

        order.setStatus(OrderStatus.FILLED_WITH_TPSL_PENDING);
        return order;
    }

    @Override
    public OrderDto cancelTPSL(OrderDto orderDto) {
        Assert.notNull(orderDto, "Order cannot be null");

        Map<String, Object> additionalInfos = orderDto.getAdditionalInfos();
        if (additionalInfos == null) {
            return orderDto;
        }

        additionalInfos.remove(TAKE_PROFIT_PRICE_KEY);
        additionalInfos.remove(STOP_LOSS_PRICE_KEY);
        additionalInfos.remove(TPSL_OPEN_ORDER_EXCHANGE_STRING_IDS);

        orderDto.setStatus(OrderStatus.FILLED);

        return orderDto;
    }

    @Override
    public Exchange getType() {
        return usdtMarginApi.getType();
    }
}
