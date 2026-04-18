package com.cosmicdeflation.cryptogenerator.service;


import com.cosmicdeflation.cryptogenerator.dto.CreateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.service.impl.StrategyValidationException;

public interface StrategyRequestValidatorService {

  void validate(CreateStrategyRequest strategyRequest) throws StrategyValidationException;

}
