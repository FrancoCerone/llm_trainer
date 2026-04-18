package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateTPSLRequest;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.Order.Status;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.exchange.SpotApiProvider;
import com.cosmicdeflation.cryptogenerator.exchange.UsdtMarginApi;
import com.cosmicdeflation.cryptogenerator.exchange.UsdtMarginApiProvider;
import com.cosmicdeflation.cryptogenerator.exchange.impl.ExchangeApiException;
import com.cosmicdeflation.cryptogenerator.factory.OrderFactory;
import com.cosmicdeflation.cryptogenerator.factory.TradingStrategyFactory;
import com.cosmicdeflation.cryptogenerator.repository.OrderRepository;
import com.cosmicdeflation.cryptogenerator.service.AuthenticationService;
import com.cosmicdeflation.cryptogenerator.service.IterationService;
import com.cosmicdeflation.cryptogenerator.service.OrderService;
import com.cosmicdeflation.cryptogenerator.service.ResourceAccessService;
import com.cosmicdeflation.cryptogenerator.specification.OrderFilterCriteria;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.cosmicdeflation.cryptogenerator.dto.PositionSide.LONG;
import static com.cosmicdeflation.cryptogenerator.utils.IntervalUtils.DEFAULT_INTERVAL_TYPE;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@Log4j2
@Component
public class OrderServiceImpl implements OrderService {

    @Autowired
    SpotApiProvider spotApiProvider;
    @Autowired
    UsdtMarginApiProvider usdtMarginApiProvider;

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    AuthenticationService authenticationService;

    @Autowired
    IterationService iterationService;

    @Autowired
    ResourceAccessService resourceAccessService;


    @Override
    public OrderDto createOrder(@Nullable TradingStrategy tradingStrategy, CreateNewOrder request) throws OrderException {
        try {
            TradingStrategyDto strategyDto = TradingStrategyFactory.create(tradingStrategy);
            Exchange exchange = request.getExchange();
            boolean isSimulation = request.isSimulation();
            OrderDto orderDto;
            Market market = request.getMarket();
            switch (market) {
                case SPOT:
                    orderDto = spotApiProvider.getSpotApi(exchange, isSimulation).newOrder(request);
                    break;
                case USDT_M:
                    orderDto = usdtMarginApiProvider.getUsdtMarginApi(exchange, isSimulation).openPosition(request);
                    break;
                default:
                    throw new OrderException(createMessage(market.name()));
            }
            orderDto.setSimulation(isSimulation);
            Date timeOfCreation = calculateTimeOfLastUpdate(Optional.ofNullable(tradingStrategy));
            User authenticatedUser = authenticationService.getAuthenticatedUser();
            Order order = OrderFactory.create(orderDto, timeOfCreation, authenticatedUser, strategyDto);
            Order savedOrder = orderRepository.save(order);
            return OrderFactory.create(savedOrder);
        } catch (Exception e) {
            String message = "An exception has been thrown while placing the order " + request.toString();
            throw new OrderException(message, e);
        }

    }


    @Override
    public OrderDto createOrder(CreateNewOrder request) throws OrderException {
        return createOrder(null, request);
    }


    @Override
    public OrderDto updateOrder(OrderDto orderDto, Date timeOfUpdate) {
        Order order = resourceAccessService.getOrder(orderDto.getId());
        return OrderFactory.create(orderRepository.save(OrderFactory.create(orderDto, order.getUser())));
    }

    @Override
    public OrderDto closeOrder(CreateNewOrder request, TradingStrategy tradingStrategy) throws OrderException {
        try {
            Exchange exchange = request.getExchange();
            boolean isSimulation = request.isSimulation();
            OrderDto orderDto;
            Market market = request.getMarket();
            switch (market) {
                case USDT_M:
                    orderDto = usdtMarginApiProvider.getUsdtMarginApi(exchange, isSimulation).closePosition(request);
                    break;
                case SPOT:
                    if (LONG.equals(request.getPositionSide())) {
                        orderDto = spotApiProvider.getSpotApi(exchange, isSimulation).newOrder(request);
                        break;
                    }
                default:
                    throw new OrderException(createMessage(market.name()));
            }
            orderDto.setSimulation(isSimulation);
            Date timeOfCreation = calculateTimeOfLastUpdate(Optional.ofNullable(tradingStrategy));
            User authenticatedUser = authenticationService.getAuthenticatedUser();
            TradingStrategyDto strategyDto = TradingStrategyFactory.create(tradingStrategy);
            Order order = OrderFactory.create(orderDto, timeOfCreation, authenticatedUser, strategyDto);
            Order savedOrder = orderRepository.save(order);
            return OrderFactory.create(savedOrder);
        } catch (Exception e) {
            throw new OrderException(e.getMessage(), e);
        }

    }


    @Override
    public OrderDto closeOrder(CreateNewOrder request) throws OrderException {
        return closeOrder(request, null);
    }


    @Override
    public OrderDto getOrder(Integer id) throws OrderException {
        Order order = resourceAccessService.getOrder(id);
        OrderDto orderDto = OrderFactory.create(order);
        if (!orderDto.hasBeenClosed()) {
            String baseAsset = orderDto.getBaseAsset();
            String quoteAsset = orderDto.getQuoteAsset();

            Exchange exchange = Exchange.valueOf(orderDto.getExchange().name());
            boolean isSimulation = orderDto.isSimulation();
            Order.Market market = Order.Market.valueOf(orderDto.getMarket().name());
            OrderDto updatedOrder = null;
            try {
                switch (market) {
                    case SPOT:
                        Long exchangeOrderId = Long.parseLong(orderDto.getExchangeOrderId());
                        updatedOrder = spotApiProvider.getSpotApi(exchange, isSimulation).getOrder(baseAsset, quoteAsset, exchangeOrderId);
                        break;
                    case USDT_M:
                        updatedOrder = usdtMarginApiProvider.getUsdtMarginApi(exchange, isSimulation).getPositionStatus(orderDto);
                        break;
                    default:
                        throw new OrderException(createMessage(market.name()));
                }
            } catch (ExchangeApiException e) {
                throw new OrderException("Error during getOrder! ", e);
            }
            if (nonNull(updatedOrder)) {
                Date timeOfUpdate = calculateTimeOfLastUpdate(orderDto.getTradingStrategy());
                orderDto = updateOrder(updatedOrder, id, timeOfUpdate);
            } else {
                orderDto = OrderFactory.create(order);
            }

        } else {
            orderDto = OrderFactory.create(order);
        }
        return orderDto;
    }

    @Override
    public OrderDto createTPSL(Integer orderId, UpdateTPSLRequest request) throws OrderException {
        Order order = resourceAccessService.getOrder(orderId);
        OrderDto orderDto = OrderFactory.create(order);
        if (order.getStatus().equals(Status.FILLED_WITH_TPSL_PENDING)) {
            throw new OrderException("The order is already in TPSL_PENDING status, need to delete before crate new TPSL");
        }
        try {
            Market market = orderDto.getMarket();
            switch (market) {
                case USDT_M:
                    boolean isSimulation = orderDto.isSimulation()
                            || (!isNull(orderDto.getTradingStrategy()) && orderDto.getTradingStrategy().isSimulation());
                    UsdtMarginApi usdtMarginApi = usdtMarginApiProvider.getUsdtMarginApi(orderDto.getExchange(), isSimulation);
                    orderDto = usdtMarginApi.createTPSL(orderDto, request);
                    break;
                case SPOT:
                default:
                    throw new OrderException(createMessage(market.name()));
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new OrderException(e.getMessage(), e);
        }

        order.setAdditionalInfos(orderDto.getAdditionalInfos());
        order.setStatus(Status.valueOf(orderDto.getStatus().name()));
        order.setTimeOfLastUpdate(calculateTimeOfLastUpdate(orderDto.getTradingStrategy()));

        return OrderFactory.create(orderRepository.save(order));
    }

    @Override
    public OrderDto cancelTPSL(Integer orderId) throws OrderException {
        Order order = resourceAccessService.getOrder(orderId);
        OrderDto orderDto = OrderFactory.create(order);

        if (orderDto.getStatus() != OrderStatus.FILLED_WITH_TPSL_PENDING) {
            throw new OrderException("Order is not in TPSL_PENDING status can't cancel it!");
        }

        try {
            Market market = orderDto.getMarket();
            switch (market) {
                case USDT_M:
                    boolean isSimulation = orderDto.isSimulation()
                            || (!isNull(orderDto.getTradingStrategy()) && orderDto.getTradingStrategy().isSimulation());
                    UsdtMarginApi usdtMarginApi = usdtMarginApiProvider.getUsdtMarginApi(orderDto.getExchange(), isSimulation);
                    orderDto = usdtMarginApi.cancelTPSL(orderDto);
                    break;
                case SPOT:
                default:
                    throw new OrderException(createMessage(market.name()));
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new OrderException(e.getMessage(), e);
        }

        order.setAdditionalInfos(orderDto.getAdditionalInfos());
        order.setStatus(Status.valueOf(orderDto.getStatus().name()));
        order.setTimeOfLastUpdate(calculateTimeOfLastUpdate(orderDto.getTradingStrategy()));
        return OrderFactory.create(orderRepository.save(order));

    }


    private Date getNormalizedDate(Date date) {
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


    @Override
    public OrderDto cancelOrder(Integer id) throws OrderException {
        Order order = resourceAccessService.getOrder(id);
        Exchange exchange = Exchange.valueOf(order.getExchange().name());
        Order.Market market = order.getMarket();
        String baseAsset = order.getBaseAsset();
        String quoteAsset = order.getQuoteAsset();
        boolean isSimulation = order.isSimulation()
                || (!isNull(order.getTradingStrategy()) && order.getTradingStrategy().isSimulation());
        Long exchangeOrderId = Long.parseLong(order.getExchangeOrderId());
        OrderDto cancelledOrder;
        switch (market) {
            case SPOT:
                cancelledOrder = spotApiProvider.getSpotApi(exchange, isSimulation).cancelOrder(baseAsset, quoteAsset, exchangeOrderId);
                break;
            default:
                throw new OrderException(createMessage(market.name()));
        }


        order.setStatus(Status.valueOf(cancelledOrder.getStatus().name()));
        Order savedOrder = orderRepository.save(order);
        return OrderFactory.create(savedOrder);
    }

    @Override
    public List<OrderDto> findOrders(OrderFilterCriteria orderFilterCriteria) {
        List<Order> orders = resourceAccessService.findOrders(orderFilterCriteria);
        return orders.stream().map(OrderFactory::create).toList();
    }

    private OrderDto updateOrder(OrderDto orderDto, Integer id, Date timeOfUpdate) {
        // TODO: maybe for MARGIN market we need to update other fields
        Order order = resourceAccessService.getOrder(id);

        order.setStatus(Order.Status.valueOf(orderDto.getStatus().name()));
        order.setFee(orderDto.getFee().getQuantity());
        order.setFeeAsset(orderDto.getFee().getAsset());
        //@TODO bisognerebbe aggiornare il time of last update solo se c'è stato un cambiamento dell'ordine
        order.setTimeOfLastUpdate(timeOfUpdate);
        order.setStatus(Status.valueOf(orderDto.getStatus().name()));
        order.setAdditionalInfos(orderDto.getAdditionalInfos());

        Order savedOrder = orderRepository.save(order);

        OrderDto newOrderDto = OrderFactory.create(savedOrder);

        //TODO: is really necessary? if yes why is on Order DB Entity?
        newOrderDto.setCumulativeQuoteQuantity(orderDto.getCumulativeQuoteQuantity());
        return newOrderDto;
    }

    @Override
    public Integer deleteAllByStreategy(TradingStrategy tradingStrategy) {

        List<Order> ordersByTradingStrategy = resourceAccessService.getOrdersByTradingStrategy(tradingStrategy);
        orderRepository.deleteAll(ordersByTradingStrategy);
        return ordersByTradingStrategy.size();
    }

    @Override
    public Optional<OrderDto> getLastOrderByTradingStrategy(TradingStrategy tradingStrategy) {
        Optional<Order> lastOrderOpt = orderRepository.findTopByTradingStrategyOrderByTimeOfCreation(tradingStrategy);
        return OrderFactory.create(lastOrderOpt);
    }


    private String createMessage(String market) {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        String methodName = stackTrace[2].getMethodName();
        return "For market: " + market + " method: " + methodName + " is not implemented!";
    }


    private Date calculateTimeOfLastUpdate(TradingStrategyDto tradingStrategyDto) {
        return calculateTimeOfLastUpdate(
                Optional.ofNullable(tradingStrategyDto)
                        .map(TradingStrategyFactory::create)
        );
    }


    private Date calculateTimeOfLastUpdate(Optional<TradingStrategy> tradingStrategyOpt) {
        if (tradingStrategyOpt.isPresent()) {
            return iterationService.getLastIterationDate(tradingStrategyOpt.get());
        } else {
            return getNormalizedDate(DateUtils.getUtcNow());
        }
    }

}
