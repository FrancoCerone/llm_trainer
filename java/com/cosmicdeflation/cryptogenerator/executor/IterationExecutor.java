package com.cosmicdeflation.cryptogenerator.executor;

import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;

import java.util.Date;

public interface IterationExecutor {

    StrategyType getStrategyType();

    StrategyIteration execute(TradingStrategy tradingStrategy, Date timeOFIteration) throws IterationException;

    default StrategyIteration initializeStrategyOnFirstIteration(StrategyIteration strategyIteration) throws IterationException, AssetServiceException, ParameterExtractorException, OrderException {
        return strategyIteration;
    }
}
