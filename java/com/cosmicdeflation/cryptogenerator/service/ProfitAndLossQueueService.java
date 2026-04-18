package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;

import java.util.Optional;

public interface ProfitAndLossQueueService {
    void send(TradingStrategy tradingStrategy, Optional<StrategyIteration> strategyIterationOpt);
}
