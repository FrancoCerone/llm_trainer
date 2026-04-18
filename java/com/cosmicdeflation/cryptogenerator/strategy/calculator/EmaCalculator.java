package com.cosmicdeflation.cryptogenerator.strategy.calculator;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import java.util.Date;

public interface EmaCalculator {

  Decimal[] calculateValues(Decimal[] valueList, Integer interval) throws Exception;

  Decimal calculateValue(Decimal[] doubleValues, Integer slowSampler) throws Exception;

  @Deprecated
  Decimal calculateWithPrecEma(Decimal precEma, Decimal price, int period) throws Exception;

  Decimal calculateEmaWithStrategy(TradingStrategy strategy, Integer emaPeriod, Date actualDate)
      throws Exception;
}
