package com.cosmicdeflation.cryptogenerator.strategy.calculator;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.exception.GradientCalculatorException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GradientCalculatorImpl implements GradientCalculator {


  @Override
  public Decimal[] calculate(Decimal[] x, Decimal[] y) throws GradientCalculatorException {
    // Check that the input arrays have the same length
    if (x.length != y.length) {
      throw new IllegalArgumentException("Input arrays must have the same length.");
    }
    int n = x.length;
    Decimal[] dydx = new Decimal[n];
    // Calculate the gradient for each interior point of the series
    for (int i = 1; i < n - 1; i++) {
      Decimal x2 = x[i + 1];
      Decimal x1 = x[i - 1];
      Decimal y1 = y[i - 1];
      Decimal y2 = y[i + 1];
      Decimal gradient = calculate(x1, y1, x2, y2);
      dydx[i] = gradient;
    }
    // Calculate the gradient at the boundary points using a forward or backward finite difference
    dydx[0] = ((y[1].subtract(y[0]).divide(x[1].subtract(x[0]))));
    dydx[n - 1] = (y[n - 1].subtract(y[n - 2]).divide(x[n - 1].subtract(x[n - 2])));
    return dydx;
  }

  @Override
  public Decimal calculate(Decimal y1, Decimal y2) throws GradientCalculatorException {
    Decimal[] x = {new Decimal(1), new Decimal(2)};
    Decimal[] y = {y1, y2};
    Decimal[] gradient = calculate(x, y);
    // in this case calculate() method will return an array of size = 2
    // but with same values!
    // so we get the first one!
    return gradient[0];
  }


  @Override
  public Decimal calculate(Decimal x1, Decimal y1, Decimal x2, Decimal y2) throws GradientCalculatorException {
    try {
      Decimal dx = x2.subtract(x1);
      Decimal dy = y2.subtract(y1);
      Decimal gradient = dy.divide(dx);
      if (!Double.isInfinite(gradient.doubleValue())) {
        return gradient;
      } else {
        throw new GradientCalculatorException("The gradient can't not be Infinity");
      }
    } catch (Exception e) {
      log.error(e.getMessage(), e);
      throw new GradientCalculatorException("Exception during gradient calculation", e);
    }

  }
}
