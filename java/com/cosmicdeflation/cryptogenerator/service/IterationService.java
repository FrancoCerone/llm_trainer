package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.Optional;

public interface IterationService {

    Date getDateOfNextIteration(TradingStrategy tradingStrategy);

    Optional<StrategyIteration> getLastIterationDone(TradingStrategy tradingStrategy);

    boolean isFirstIteration(TradingStrategy tradingStrategy);

    StrategyIteration save(StrategyIteration strategyIteration) throws IterationException;

    Optional<StrategyIteration> getLastIteration(TradingStrategy tradingStrategy);

    StrategyIteration createNewIterationByDate(TradingStrategy tradingStrategy, Date timeOfIteration, StrategyIteration.IterationStatus iterationStatus) throws IterationException;

    Date getLastIterationDate(TradingStrategy tradingStrategy);

    Integer deleteAllByStrategy(TradingStrategy tradingStrategy);

    void deleteAllExceptLastByStrategy(TradingStrategy strategy, StrategyIteration lastIteration);

    Page<StrategyIteration> getIterationsByStrategy(TradingStrategy tradingStrategy, Pageable pageable);


    /**
     * Get all iterations with IN_ERROR status for a specific strategy, paginated
     */
    Page<StrategyIteration> getIterationsInErrorByStrategy(TradingStrategy tradingStrategy, Pageable pageable);

    void logExceptionErrorOnIteration(TradingStrategy tradingStrategy, Exception e);
}
