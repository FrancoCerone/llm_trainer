package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIterationLog;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface StrategyIterationLogRepository extends CrudRepository<StrategyIterationLog, Integer> {

    void deleteByStrategyIteration_TradingStrategy_Id(Integer strategyId);

    void deleteByStrategyIterationIn(Collection<StrategyIteration> strategyIteration);

}
