package com.cosmicdeflation.cryptogenerator.strategy.calculator;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.exception.GradientCalculatorException;
import org.springframework.stereotype.Component;

@Component
public interface GradientCalculator {

  Decimal[] calculate(Decimal[] x, Decimal[] y) throws GradientCalculatorException;


  Decimal calculate(Decimal y1, Decimal y2) throws GradientCalculatorException;

  Decimal calculate(Decimal x1, Decimal y1, Decimal x2, Decimal y2) throws GradientCalculatorException;

}
