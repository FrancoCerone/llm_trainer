package com.cosmicdeflation.cryptogenerator.strategy.calculator;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import java.util.Date;
import java.util.List;

public interface RsiCalculator {

  Decimal calculateRsi(List<Decimal> valueList, Integer interval) throws Exception;

  Decimal calculateRsi(Decimal[] valueList, Integer interval) throws Exception;

  Decimal[] calculateRsiValues(Decimal[] valueList, Integer interval) throws Exception;

  Decimal calculateRsiWithStrategy(TradingStrategy strategy, Date actualDate, Integer rsiPeriod)
      throws Exception;
}
