package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.dto.TradeDto;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.Trade;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.factory.TradeFactory;
import com.cosmicdeflation.cryptogenerator.repository.TradeRepository;
import com.cosmicdeflation.cryptogenerator.service.ResourceAccessService;
import com.cosmicdeflation.cryptogenerator.service.TradeService;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class TradeServiceImpl implements TradeService {

    TradeRepository tradeRepository;

    ResourceAccessService resourceAccessService;

    public TradeServiceImpl(TradeRepository tradeRepository, ResourceAccessService resourceAccessService) {
        this.tradeRepository = tradeRepository;
        this.resourceAccessService = resourceAccessService;
    }


    private TradeDto openTrade(Order openTradeOrder) {
        Trade openTrade = Trade.builder()
                .openOrder(openTradeOrder)
                .build();
        Trade openedTrade = tradeRepository.save(openTrade);
        return TradeFactory.create(openedTrade);
    }

    @Override
    public TradeDto openTrade(OrderDto openTradeOrderDto) {
        Order openTradeOrder = resourceAccessService.getOrder(openTradeOrderDto.getId());
        return openTrade(openTradeOrder);
    }

    private TradeDto closeTrade(Order openTradeOrder, Order closeTradeOrder) {
        Trade trade = resourceAccessService.getTradeByOpenOrder(openTradeOrder.getId());
        trade.setCloseOrder(closeTradeOrder);
        Trade closedTrade = tradeRepository.save(trade);
        return TradeFactory.create(closedTrade);
    }

    @Override
    public List<TradeDto> getTradesByCloseOrders(List<OrderDto> orderDtoList) {
        Set<Trade> trades = new HashSet<>();
        orderDtoList.forEach(orderDto -> {
            Order order = resourceAccessService.getOrder(orderDto.getId());
            tradeRepository.findByCloseOrder(order)
                    .ifPresent(trade -> trades.add(trade));
        });

        return trades.stream()
                .map(TradeFactory::create)
                .toList();
    }


    @Override
    public TradeDto closeTrade(OrderDto openTradeOrderDto, OrderDto closeTradeOrderDto) {
        Order openTradeOrder = resourceAccessService.getOrder(openTradeOrderDto.getId());
        Order closeTradeOrder = resourceAccessService.getOrder(closeTradeOrderDto.getId());
        return closeTrade(openTradeOrder, closeTradeOrder);
    }

    public boolean isOpenTradeOrder(OrderDto orderDto) {
        Order order = resourceAccessService.getOrder(orderDto.getId());
        Optional<Trade> optionalTradeByOpenOrder = tradeRepository.findByOpenOrder(order);
        return optionalTradeByOpenOrder.isPresent();
    }

    public boolean isCloseTradeOrder(OrderDto orderDto) {
        Order order = resourceAccessService.getOrder(orderDto.getId());
        Optional<Trade> optionalTradeByCloseOrder = tradeRepository.findByCloseOrder(order);
        return optionalTradeByCloseOrder.isPresent();
    }

    @Override
    public Integer deleteAllByStrategy(TradingStrategy tradingStrategy) {
        List<Trade> allTradesByStrategy = resourceAccessService.getAllTradesByStrategy(tradingStrategy);
        tradeRepository.deleteAll(allTradesByStrategy);
        return allTradesByStrategy.size();
    }

    @Override
    public Optional<Trade> getOpenTradeByStrategy(TradingStrategy tradingStrategy) {
        if (tradingStrategy.isSimulation()) {
            return tradeRepository.findTopByOpenOrder_TradingStrategyAndCloseOrderIsNull(tradingStrategy);
        }
        return resourceAccessService.getAllTradesByStrategy(tradingStrategy).stream()
                .filter(t -> t.getOpenOrder() != null && t.getCloseOrder() == null)
                .findFirst();
    }

    @Override
    public Optional<Trade> getLastClosedTradeByStrategy(TradingStrategy tradingStrategy) {
        if (tradingStrategy.isSimulation()) {
            return tradeRepository.findTopByCloseOrder_TradingStrategyAndCloseOrderIsNotNullOrderByCloseOrder_TimeOfCreationDesc(tradingStrategy);
        }
        return resourceAccessService.getAllTradesByStrategy(tradingStrategy).stream()
                .filter(t -> t.getCloseOrder() != null)
                .max(Comparator.comparing(t -> t.getCloseOrder().getTimeOfCreation()));
    }
}
