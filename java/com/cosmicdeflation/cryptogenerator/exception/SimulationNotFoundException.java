package com.cosmicdeflation.cryptogenerator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class SimulationNotFoundException extends RuntimeException {

  public SimulationNotFoundException(Integer strategyId) {
    super(String.format("Simulation id=%d not found", strategyId));
  }
}
