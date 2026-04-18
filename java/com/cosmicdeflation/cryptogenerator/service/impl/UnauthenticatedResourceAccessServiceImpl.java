package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.Trade;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.exception.OrderNotFoundException;
import com.cosmicdeflation.cryptogenerator.exception.TradeNotFoundException;
import com.cosmicdeflation.cryptogenerator.exception.TradingStrategyNotFoundException;
import com.cosmicdeflation.cryptogenerator.exception.UserNotFoundException;
import com.cosmicdeflation.cryptogenerator.repository.OrderRepository;
import com.cosmicdeflation.cryptogenerator.repository.TradeRepository;
import com.cosmicdeflation.cryptogenerator.repository.TradingStrategyRepository;
import com.cosmicdeflation.cryptogenerator.repository.UserRepository;
import com.cosmicdeflation.cryptogenerator.service.ResourceAccessService;
import com.cosmicdeflation.cryptogenerator.specification.OrderFilterCriteria;
import com.cosmicdeflation.cryptogenerator.specification.OrderSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Stream;

@Component("unauthenticatedResourceAccessService")
public class UnauthenticatedResourceAccessServiceImpl implements ResourceAccessService {

    @Autowired
    private TradingStrategyRepository tradingStrategyRepository;


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private TradeRepository tradeRepository;

    @Override
    public TradingStrategy getTradingStrategy(Integer id) {
        return tradingStrategyRepository.findById(id)
                .orElseThrow(() -> new TradingStrategyNotFoundException(id));
    }

    @Override
    public User getUser(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    public Order getOrder(Integer id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    public List<Order> findOrders(OrderFilterCriteria criteria) {
        Specification<Order> specification = OrderSpecification.build(criteria);
        return orderRepository.findAll(specification);
    }

    @Override
    @Deprecated
    public List<Order> getOrdersByTradingStrategy(TradingStrategy tradingStrategy) {
        //@TODO usare il metodo findOrders al posto del getOrdersByTradingStrategy
        //@TODO e fare anche l'overloading con il sorting
        return orderRepository.findAllByTradingStrategy(tradingStrategy);
    }

    @Override
    public Trade getTrade(Integer id) {
        return tradeRepository.findById(id)
                .orElseThrow(() -> new TradeNotFoundException(id));
    }

    @Override
    public Trade getTradeByOpenOrder(Integer openOrderId) {
        Order openOrder = getOrder(openOrderId);
        return getTradeByOpenOrder(openOrder);
    }

    @Override
    public Trade getTradeByCloseOrder(Integer closeOrderId) {
        Order closeOrder = getOrder(closeOrderId);
        return getTradeByCloseOrder(closeOrder);
    }

    @Override
    public Trade getTradeByOpenOrder(Order openOrder) {
        return tradeRepository.findByOpenOrder(openOrder)
                .orElseThrow(() -> new TradeNotFoundException(openOrder));
    }

    @Override
    public Trade getTradeByCloseOrder(Order closeOrder) {
        return tradeRepository.findByCloseOrder(closeOrder)
                .orElseThrow(() -> new TradeNotFoundException(closeOrder));
    }

    @Override
    public List<Trade> getAllTradesByStrategy(TradingStrategy tradingStrategy) {
        List<Order> orders = orderRepository.findAllByTradingStrategy(tradingStrategy);
        if (orders.isEmpty()) {
            return List.of();
        }

        return Stream.concat(
                        tradeRepository.findAllByOpenOrderIn(orders).stream(),
                        tradeRepository.findAllByCloseOrderIn(orders).stream()
                )
                .distinct()
                .toList();
    }

}
