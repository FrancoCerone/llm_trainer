package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.Trade;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import java.util.Collection;
import java.util.Optional;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TradeRepository extends CrudRepository<Trade, Integer> {

    Optional<Trade> findByOpenOrder(Order order);

    Optional<Trade> findByCloseOrder(Order order);

    List<Trade> findAllByOpenOrderIn(Collection<Order> orders);

    List<Trade> findAllByCloseOrderIn(Collection<Order> orders);

    Optional<Trade> findTopByOpenOrder_TradingStrategyAndCloseOrderIsNull(TradingStrategy tradingStrategy);

    Optional<Trade> findTopByCloseOrder_TradingStrategyAndCloseOrderIsNotNullOrderByCloseOrder_TimeOfCreationDesc(TradingStrategy tradingStrategy);
}
