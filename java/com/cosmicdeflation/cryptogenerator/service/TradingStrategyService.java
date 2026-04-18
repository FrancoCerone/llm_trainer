package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.CreateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.dto.TradingStrategyDto;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.service.impl.StrategyValidationException;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategyFilterCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public interface TradingStrategyService {

    TradingStrategy createTradingStrategy(CreateStrategyRequest request) throws StrategyValidationException;

    TradingStrategyDto get(Integer id);

    Page<TradingStrategyDto> getStrategiesForAuthenticatedUser(TradingStrategyFilterCriteria filterCriteria, Pageable pageable);

    TradingStrategyDto update(Integer id, UpdateStrategyRequest request);

    TradingStrategyDto update(Integer id, TradingStrategy tradingStrategy);

    Integer deleteIterationData(Integer id);

    void deleteStrategy(Integer id, boolean force);

    void updateToErrorAndLogException(TradingStrategy strategy, Exception e);

    List<TradingStrategy> findBySpecification(Specification<TradingStrategy> specification);

}
