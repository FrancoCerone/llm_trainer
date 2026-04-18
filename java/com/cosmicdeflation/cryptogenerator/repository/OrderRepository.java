package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends CrudRepository<Order, Integer>, JpaSpecificationExecutor<Order> {

    List<Order> findAllByTradingStrategy(TradingStrategy tradingStrategy);

    Optional<Order> findTopByTradingStrategyOrderByTimeOfCreation(TradingStrategy tradingStrategy);

    Optional<Order> findFirstByExchangeOrderId(String exchangeOrderId);


    @Override
    <S extends Order> S save(S entity);
}
