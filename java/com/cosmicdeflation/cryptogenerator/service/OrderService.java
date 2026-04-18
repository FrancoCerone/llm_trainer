package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateTPSLRequest;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.specification.OrderFilterCriteria;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface OrderService {

    OrderDto createOrder(CreateNewOrder request) throws OrderException;

    OrderDto updateOrder(OrderDto orderDto, Date timeOfUpdate);

    OrderDto createOrder(TradingStrategy tradingStrategy, CreateNewOrder request) throws OrderException;

    OrderDto closeOrder(CreateNewOrder request, TradingStrategy tradingStrategy) throws OrderException;

    OrderDto closeOrder(CreateNewOrder request) throws OrderException;

    OrderDto getOrder(Integer id) throws OrderException;

    OrderDto cancelOrder(Integer id) throws OrderException;

    List<OrderDto> findOrders(OrderFilterCriteria orderFilterCriteria);

    Integer deleteAllByStreategy(TradingStrategy tradingStrategy);

    Optional<OrderDto> getLastOrderByTradingStrategy(TradingStrategy tradingStrategy);

    OrderDto createTPSL(Integer id, UpdateTPSLRequest request) throws OrderException;

    OrderDto cancelTPSL(Integer orderId) throws OrderException;

}
