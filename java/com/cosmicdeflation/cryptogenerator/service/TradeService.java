package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.dto.TradeDto;
import com.cosmicdeflation.cryptogenerator.entity.Trade;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;

import java.util.List;
import java.util.Optional;

public interface TradeService {

    TradeDto openTrade(OrderDto orderDto);

    List<TradeDto> getTradesByCloseOrders(List<OrderDto> orderDtoList);

    TradeDto closeTrade(OrderDto openTradeOrderDto, OrderDto closeTradeOrderDto);

    boolean isOpenTradeOrder(OrderDto orderDto);

    boolean isCloseTradeOrder(OrderDto orderDto);

    Integer deleteAllByStrategy(TradingStrategy tradingStrategy);

    Optional<Trade> getOpenTradeByStrategy(TradingStrategy tradingStrategy);

    Optional<Trade> getLastClosedTradeByStrategy(TradingStrategy tradingStrategy);
}
