package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration.IterationStatus;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StrategyIterationRepository extends CrudRepository<StrategyIteration, Integer> {

    long countByTradingStrategy(TradingStrategy tradingStrategy);

    Optional<StrategyIteration> findTopByTradingStrategyOrderByIterationIndexDesc(TradingStrategy tradingStrategy);

    Optional<StrategyIteration> findTopByTradingStrategyAndStatusEqualsOrderByIterationIndexDesc(TradingStrategy tradingStrategy, IterationStatus status);

    Integer deleteAllByTradingStrategy(TradingStrategy tradingStrategy);

    List<StrategyIteration> findAllByTradingStrategy(TradingStrategy tradingStrategy);

    Page<StrategyIteration> findAllByTradingStrategy(TradingStrategy tradingStrategy, Pageable pageable);

    /**
     * Find all iterations with IN_ERROR status for a specific strategy, ordered by iteration index descending
     */
    Page<StrategyIteration> findAllByTradingStrategyAndStatusOrderByIterationIndexDesc(TradingStrategy tradingStrategy, IterationStatus status, Pageable pageable);

}
