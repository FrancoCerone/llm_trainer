package com.cosmicdeflation.cryptogenerator.exception;

public class SimulationParamNotFoundException extends RuntimeException {

  public SimulationParamNotFoundException(String paramName) {

    super("Param with name=" + paramName + " not found");
  }
}
