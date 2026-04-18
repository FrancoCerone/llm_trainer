package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.Trade;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.exception.OrderNotFoundException;
import com.cosmicdeflation.cryptogenerator.exception.TradeNotFoundException;
import com.cosmicdeflation.cryptogenerator.exception.TradingStrategyNotFoundException;
import com.cosmicdeflation.cryptogenerator.exception.UserNotFoundException;
import com.cosmicdeflation.cryptogenerator.service.AuthenticationService;
import com.cosmicdeflation.cryptogenerator.service.ResourceAccessService;
import com.cosmicdeflation.cryptogenerator.specification.OrderFilterCriteria;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Log4j2
@Component("resourceAccessService")
public class ResourceAccessServiceImpl implements ResourceAccessService {


    final private ResourceAccessService unauthenticatedResourceAccessService;

    private AuthenticationService authenticationService;

    public ResourceAccessServiceImpl(
            ResourceAccessService unauthenticatedResourceAccessService,
            AuthenticationService authenticationService
    ) {
        this.unauthenticatedResourceAccessService = unauthenticatedResourceAccessService;
        this.authenticationService = authenticationService;
    }

    @Override
    public TradingStrategy getTradingStrategy(Integer id) {
        TradingStrategy tradingStrategy = unauthenticatedResourceAccessService.getTradingStrategy(id);

        if (!canAccess(tradingStrategy)) {
            throw new TradingStrategyNotFoundException(id);
        }

        return tradingStrategy;
    }


    @Override
    public User getUser(Integer id) {
        User user = unauthenticatedResourceAccessService.getUser(id);

        if (!canAccess(user)) {
            throw new UserNotFoundException(id);
        }
        return user;
    }

    @Override
    public Order getOrder(Integer id) {
        Order order = unauthenticatedResourceAccessService.getOrder(id);

        if (!canAccess(order)) {
            throw new OrderNotFoundException(id);
        }
        return order;
    }

    @Override
    public List<Order> findOrders(OrderFilterCriteria criteria) {
        User authenticatedUser = authenticationService.getAuthenticatedUser();
        criteria.setUser(authenticatedUser);

        return unauthenticatedResourceAccessService.findOrders(criteria);
    }

    @Override
    public List<Order> getOrdersByTradingStrategy(TradingStrategy tradingStrategy) {
        List<Order> orders = unauthenticatedResourceAccessService.getOrdersByTradingStrategy(tradingStrategy);

        return orders.stream()
                .filter(this::canAccess)
                .toList();
    }

    @Override
    public Trade getTrade(Integer id) {
        Trade trade = unauthenticatedResourceAccessService.getTrade(id);

        if (!canAccess(trade)) {
            throw new TradeNotFoundException(id);
        }
        return trade;
    }

    @Override
    public Trade getTradeByOpenOrder(Integer openOrderId) {
        Trade trade = unauthenticatedResourceAccessService.getTradeByOpenOrder(openOrderId);

        if (!canAccess(trade)) {
            throw new TradeNotFoundException();
        }
        return trade;
    }

    @Override
    public Trade getTradeByCloseOrder(Integer closeOrderId) {
        Trade trade = unauthenticatedResourceAccessService.getTradeByCloseOrder(closeOrderId);

        if (!canAccess(trade)) {
            throw new TradeNotFoundException();
        }
        return trade;
    }

    @Override
    public Trade getTradeByOpenOrder(Order openOrder) {
        Trade trade = unauthenticatedResourceAccessService.getTradeByOpenOrder(openOrder);

        if (!canAccess(trade)) {
            throw new TradeNotFoundException();
        }
        return trade;
    }

    @Override
    public Trade getTradeByCloseOrder(Order closeOrder) {
        Trade trade = unauthenticatedResourceAccessService.getTradeByCloseOrder(closeOrder);

        if (!canAccess(trade)) {
            throw new TradeNotFoundException();
        }
        return trade;
    }

    @Override
    public List<Trade> getAllTradesByStrategy(TradingStrategy tradingStrategy) {
        List<Trade> tradeList = unauthenticatedResourceAccessService.getAllTradesByStrategy(tradingStrategy);
        for (Trade trade : tradeList) {
            if (!canAccess(trade)) {
                throw new TradeNotFoundException();
            }
        }
        return tradeList;
    }


    private boolean canAccess(TradingStrategy tradingStrategy) {
        User authenticatedUser = authenticationService.getAuthenticatedUser();
        boolean canAccess = tradingStrategy.getUser().equals(authenticatedUser);
        if (!canAccess) {
            log.warn("User " + authenticatedUser.getId() + " attempted to access strategy with ID " + tradingStrategy.getId() + " without proper permissions.");
        }
        return canAccess;
    }

    private boolean canAccess(User user) {
        User authenticatedUser = authenticationService.getAuthenticatedUser();
        return user.equals(authenticatedUser);
    }

    private boolean canAccess(Order order) {
        User authenticatedUser = authenticationService.getAuthenticatedUser();
        return order.getUser().getId().equals(authenticatedUser.getId());
    }

    private boolean canAccess(Trade trade) {
        Optional<Order> optionalOpenOrder = Optional.ofNullable(trade.getOpenOrder());
        Optional<Order> optionalCloseOrder = Optional.ofNullable(trade.getCloseOrder());
        boolean canAccessOpenOrder = optionalOpenOrder.isEmpty() || canAccess(optionalOpenOrder.get());
        boolean canAccessCloseOrder = optionalCloseOrder.isEmpty() || canAccess(optionalCloseOrder.get());
        return canAccessOpenOrder && canAccessCloseOrder;
    }
}
