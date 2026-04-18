package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.Trade;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.specification.OrderFilterCriteria;

import java.util.List;

public interface ResourceAccessService {

    TradingStrategy getTradingStrategy(Integer id);

    User getUser(Integer id);

    Order getOrder(Integer id);


    List<Order> findOrders(OrderFilterCriteria criteria);

    List<Order> getOrdersByTradingStrategy(TradingStrategy tradingStrategy);

    Trade getTrade(Integer id);

    Trade getTradeByOpenOrder(Integer openOrderId);

    Trade getTradeByCloseOrder(Integer closeOrderId);

    Trade getTradeByOpenOrder(Order openOrder);

    Trade getTradeByCloseOrder(Order closeOrder);

    List<Trade> getAllTradesByStrategy(TradingStrategy tradingStrategy);
}
