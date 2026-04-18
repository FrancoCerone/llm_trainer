package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.IterationDto;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;

import java.util.Optional;

public interface IterationQueueService {
    void send(TradingStrategy tradingStrategy, Optional<StrategyIteration> strategyIterationOpt, IntervalType intervalType);

    void rescheduleDueToFutureExecutionTime(IterationDto iteration);
}
