package com.cosmicdeflation.cryptogenerator.strategy.ema.condition;

import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;

import java.util.Date;

public class ConditionTimeUtil {

    /**
     * Metodo statico condiviso da CrossConditionService e RsiConditionService.
     */
    public static boolean isEventOccurredInIterations(Date timeOfIteration,
                                                      Date timeOfEvent,
                                                      int numberOfIteration,
                                                      TradingStrategy tradingStrategy) {
        IntervalType intervalType = tradingStrategy.getIntervalType();
        long multiplierByInterval = intervalType.milliseconds();
        long timeByIntervalType = multiplierByInterval * numberOfIteration;
        long timeDifferenceInMillis = timeOfIteration.getTime() - timeOfEvent.getTime();
        return timeDifferenceInMillis <= timeByIntervalType;
    }

    private ConditionTimeUtil() {
        // Utility class: costruttore privato
    }
}


