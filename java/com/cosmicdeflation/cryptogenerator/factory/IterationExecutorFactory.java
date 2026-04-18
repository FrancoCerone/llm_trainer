package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy.Type;
import com.cosmicdeflation.cryptogenerator.executor.IterationExecutor;
import com.cosmicdeflation.cryptogenerator.service.ResourceAccessService;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class IterationExecutorFactory {


  @Autowired
  ResourceAccessService unauthenticatedResourceAccessService;

  Map<StrategyType, IterationExecutor> executors;

  public IterationExecutorFactory(List<IterationExecutor> executors) {
    this.executors = executors.stream()
        .collect(Collectors.toMap(IterationExecutor::getStrategyType, Function.identity()));
  }


  public IterationExecutor getExecutorByType(Type strategyIntervalType) {
    return executors.get(StrategyType.getType(strategyIntervalType));
  }
}
