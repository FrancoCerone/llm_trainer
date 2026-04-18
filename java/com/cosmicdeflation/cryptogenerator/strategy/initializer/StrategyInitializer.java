package com.cosmicdeflation.cryptogenerator.strategy.initializer;

import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;

public interface StrategyInitializer {
    StrategyIteration initialize(StrategyIteration strategyIteration) throws IterationException, AssetServiceException, ParameterExtractorException, OrderException;
}
