package com.cosmicdeflation.cryptogenerator.strategy.ema.condition;

import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.strategy.ema.StrategyAdditionalData;
import com.cosmicdeflation.cryptogenerator.strategy.ema.StrategyEvent;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

import static com.cosmicdeflation.cryptogenerator.executor.EmaIterationExecutor.EVENT_TYPE;
import static com.cosmicdeflation.cryptogenerator.executor.EmaIterationExecutor.RSI_EVENT;

@Service
public class RsiConditionService extends AbstractConditionService {

    /**
     * Verifica se la condizione RSI NON è soddisfatta (true = NON soddisfatta).
     * Manteniamo la firma e la logica invariata.
     */
    public ConditionStatus getRsiCondition(StrategyAdditionalData strategyData,
                                           Date iterationTime,
                                           TradingStrategy tradingStrategy,
                                           Optional<String> rsiEventToOpenLongOpt,
                                           Integer maxIterationSinceToOpenLong) {
        return evaluateCondition(rsiEventToOpenLongOpt, () -> {
            Optional<StrategyEvent> lastRsiEventOpt = strategyData.findLastEventByName(RSI_EVENT);
            if (lastRsiEventOpt.isEmpty()) {
                return true;
            }
            if (!isRsiConditionMet(
                    lastRsiEventOpt.get(),
                    iterationTime,
                    tradingStrategy,
                    rsiEventToOpenLongOpt.get(),
                    maxIterationSinceToOpenLong
            )) {
                return true;
            }
            return false;
        });

    }

    // ----------------------------------------------------
    // Metodi di supporto (spostati qui dal vecchio EmaPositionUtil)
    // ----------------------------------------------------
    private boolean isRsiConditionMet(StrategyEvent lastRsiEventOrNull,
                                      Date iterationTime,
                                      TradingStrategy tradingStrategy,
                                      String rsiEventToOpenPosition,
                                      Integer maxIterationSince) {

        Date timeOfEvent = lastRsiEventOrNull.getTimeOfEvent();
        if (!isRightRsiEvent(lastRsiEventOrNull, rsiEventToOpenPosition)) {
            return false;
        }
        return ConditionTimeUtil.isEventOccurredInIterations(
                iterationTime,
                timeOfEvent,
                maxIterationSince,
                tradingStrategy
        );
    }

    private static boolean isRightRsiEvent(StrategyEvent lastRsiEventOrNull, String rsiEvent) {
        if (rsiEvent == null) {
            // se è null non dobbiamo controllare
            return true;
        }
        return lastRsiEventOrNull.valueByName(EVENT_TYPE).equals(rsiEvent);
    }

}


