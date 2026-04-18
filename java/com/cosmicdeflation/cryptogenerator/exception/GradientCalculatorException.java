package com.cosmicdeflation.cryptogenerator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class GradientCalculatorException extends Exception {

  public GradientCalculatorException(String message) {
    super(message);
  }

  public GradientCalculatorException(String message, Throwable t) {
    super(message, t);
  }
}
